package com.github.mnesikos.husbandry.network;

import com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

import static com.github.mnesikos.husbandry.Husbandry.loc;

public record ServerBoundUnassignAnimalPacket(BlockPos pos, UUID animalUUID) implements CustomPacketPayload {
    public static final Type<ServerBoundUnassignAnimalPacket> TYPE = new Type<>(loc("unassign_animal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerBoundUnassignAnimalPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ServerBoundUnassignAnimalPacket::pos,
            UUIDUtil.STREAM_CODEC,
            ServerBoundUnassignAnimalPacket::animalUUID,
            ServerBoundUnassignAnimalPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundUnassignAnimalPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Level level = player.level();
                if (level.getBlockEntity(packet.pos()) instanceof AnimalHomeBlockEntity animalHomeBlockEntity) {
                    animalHomeBlockEntity.unassignAnimal(packet.animalUUID());
                }
            }
        });
    }

}