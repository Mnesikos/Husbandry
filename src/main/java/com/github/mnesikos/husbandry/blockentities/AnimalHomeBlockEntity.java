package com.github.mnesikos.husbandry.blockentities;


import com.github.mnesikos.husbandry.block.HusbandryBlocks;
import com.github.mnesikos.husbandry.gui.AnimalHomeMenu;
import com.github.mnesikos.husbandry.tags.HusbandryTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.github.mnesikos.husbandry.dataattachments.HusbandryAttachmentTypes.HOME;

public class AnimalHomeBlockEntity extends BlockEntity implements MenuProvider {
    public static final int MAX_ASSIGNED_ANIMALS = 8;
    private String name = getHomeType() == AnimalHomeType.BARN ? "Barn" : "Coop";
    private List<UUID> assignedAnimals = new ArrayList<>();

    public AnimalHomeBlockEntity(BlockPos pos, BlockState state) {
        super(HusbandryBlockEntities.ANIMAL_MANAGER.get(), pos, state);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        // Does this need ticking logic? Probably not right?
    }

    public AnimalHomeType getHomeType() {
        return this.getBlockState().is(HusbandryBlocks.BARN_MANAGER.get()) ? AnimalHomeType.BARN : AnimalHomeType.COOP;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(this.getHomeType() == AnimalHomeType.BARN ? "block.husbandry.barn_manager" : "block.husbandry.coop_manager");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new AnimalHomeMenu(containerId, inventory, this);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
    }

    public List<UUID> getAssignedAnimals() {
        return this.assignedAnimals;
    }

    public boolean getIsAssignedHere(UUID uuid) {
        return this.assignedAnimals.contains(uuid);
    }

    public List<Entity> getNearbyUnassignedAnimals(Level level) {
        double diameter = 16;
        AABB area = AABB.ofSize(Vec3.atCenterOf(this.getBlockPos()), diameter, diameter, diameter);
        return level.getEntities((Entity) null, area, entity ->
                entity.getType().is(HusbandryTags.EntityTypes.HUSBANDRY_ANIMAL) &&
                        entity.getType().is(this.getHomeType() == AnimalHomeType.BARN ? HusbandryTags.EntityTypes.BARN_ANIMAL : HusbandryTags.EntityTypes.COOP_ANIMAL) &&
                        !entity.hasData(HOME)
        ).stream().toList();
    }

    public List<Entity> getAssignedAnimalsAsEntities(ServerLevel level, boolean removeIfMissing) {
        List<Entity> foundEntities = new ArrayList<>();
        List<UUID> missingEntities = new ArrayList<>();
        for (UUID uuid : this.assignedAnimals) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                foundEntities.add(entity);
            } else if (removeIfMissing) {
                missingEntities.add(uuid);
            }
        }

        if (removeIfMissing && !missingEntities.isEmpty()) this.assignedAnimals.removeAll(missingEntities);
        return foundEntities;
    }

    public boolean recallAnimal(ServerLevel level, UUID uuid, boolean removeIfMissing) {
        Entity entity = level.getEntity(uuid);
        if (entity == null) {
            if (removeIfMissing) assignedAnimals.remove(uuid);
            return false;
        }
        entity.moveTo(this.getBlockPos().above(), 0, 0);
        return true;
    }

    public void assignAnimal(UUID uuid) {
        if (uuid == null) return;
        if (assignedAnimals.size() >= MAX_ASSIGNED_ANIMALS || assignedAnimals.contains(uuid)) {
            return;
        }
        assignedAnimals.add(uuid);
        Entity entity = ((ServerLevel) this.level).getEntity(uuid);

        if (entity != null) {
            entity.setData(HOME, this.getBlockPos());
        }
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
    }

    public void unassignAnimal(UUID uuid) {
        if (uuid == null) return;
        assignedAnimals.remove(uuid);
        Entity entity = ((ServerLevel) this.level).getEntity(uuid);

        if (entity != null) {
            entity.removeData(HOME);
        }
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);

        nbt.putString("name", this.name);
        if (this.assignedAnimals != null && !this.assignedAnimals.isEmpty()) {
            ListTag animalList = new ListTag();
            for (UUID uuid : this.assignedAnimals) {
                if (uuid != null) animalList.add(NbtUtils.createUUID(uuid));
            }
            nbt.put("assigned_animals", animalList);
        }
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);

        if (nbt.contains("name", Tag.TAG_STRING)) {
            this.name = nbt.getString("name");
        }
        this.assignedAnimals = new ArrayList<>();
        if (nbt.contains("assigned_animals", Tag.TAG_LIST)) {
            ListTag animalList = nbt.getList("assigned_animals", Tag.TAG_INT_ARRAY);
            for (Tag animal : animalList) {
                if (animal.getId() == Tag.TAG_INT_ARRAY) this.assignedAnimals.add(NbtUtils.loadUUID(animal));
            }
        }
    }


    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return saveCustomOnly(provider);
    }

    public enum AnimalHomeType {
        BARN,
        COOP
    }
}