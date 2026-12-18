package com.github.mnesikos.husbandry.network;

import com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity;
import com.github.mnesikos.husbandry.gui.AssignAnimalsMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

import static com.github.mnesikos.husbandry.Husbandry.loc;

public record ServerBoundOpenAssignAnimalsMenuPacket(BlockPos pos) implements CustomPacketPayload {
    public static final Type<ServerBoundOpenAssignAnimalsMenuPacket> TYPE = new Type<>(loc("open_assign_animals_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerBoundOpenAssignAnimalsMenuPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ServerBoundOpenAssignAnimalsMenuPacket::pos,
            ServerBoundOpenAssignAnimalsMenuPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundOpenAssignAnimalsMenuPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Level level = player.level();
                if (level.getBlockEntity(packet.pos()) instanceof AnimalHomeBlockEntity animalHomeBlockEntity) {
                    List<Entity> animals = animalHomeBlockEntity.getNearbyUnassignedAnimals(level);
                    player.openMenu(new SimpleMenuProvider((cId, inv, playerEntity) -> new AssignAnimalsMenu(cId, inv, animalHomeBlockEntity), Component.translatable("container.cozycafe.menu_selector")),
                            buffer -> {
                                buffer.writeBlockPos(packet.pos());
                                ByteBufCodecs.VAR_INT.encode(buffer, animalHomeBlockEntity.getAssignedAnimals().size());
                                ByteBufCodecs.VAR_INT.encode(buffer, animals.size());
                                for (Entity entity : animals) {
                                    ByteBufCodecs.VAR_INT.encode(buffer, entity.getId());
                                }
                            }
                    );
                }
            }
        });
    }

}