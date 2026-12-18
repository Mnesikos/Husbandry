package com.github.mnesikos.husbandry.gui;

import com.github.mnesikos.husbandry.block.HusbandryBlocks;
import com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

public class AnimalHomeMenu extends AbstractContainerMenu {
    public final AnimalHomeBlockEntity blockEntity;
    private final Level level;
    private final List<Entity> assignedEntities = new ArrayList<>();

    public AnimalHomeMenu(int pContainerId, Inventory pPlayerInventory, RegistryFriendlyByteBuf buf) {
        this(pContainerId, pPlayerInventory, pPlayerInventory.player.level().getBlockEntity(buf.readBlockPos()));
        int size = ByteBufCodecs.VAR_INT.decode(buf);
        for (int i = 0; i < size; i++) {
            int entityId = ByteBufCodecs.VAR_INT.decode(buf);
            Entity entity = this.level.getEntity(entityId);
            if (entity != null) {
                this.assignedEntities.add(entity);
            }
        }
    }

    public AnimalHomeMenu(int pContainerId, Inventory pPlayerInventory, BlockEntity entity) {
        super(HusbandryMenus.ANIMAL_HOME_MENU.get(), pContainerId);
        this.level = pPlayerInventory.player.level();
        blockEntity = ((AnimalHomeBlockEntity) entity);
        if (this.level instanceof ServerLevel serverLevel && this.blockEntity != null) {
            this.assignedEntities.addAll(this.blockEntity.getAssignedAnimalsAsEntities(serverLevel, false));
        }
        this.broadcastChanges();
    }

    public String getName() {
        return this.blockEntity.getName();
    }

    public void setName(String name) {
        this.blockEntity.setName(name);
    }

    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, HusbandryBlocks.BARN_MANAGER.get()) || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, HusbandryBlocks.COOP_MANAGER.get());
    }

    public List<Entity> getAssignedAnimals() {
        return List.copyOf(this.assignedEntities);
    }

    public void removeFromClientMenu(int index) {
        this.assignedEntities.remove(index);
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        return null;
    }


}