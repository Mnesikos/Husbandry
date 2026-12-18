package com.github.mnesikos.husbandry.network;

import com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

import static com.github.mnesikos.husbandry.Husbandry.loc;

public record ServerBoundRecallAnimalPacket(BlockPos pos, UUID animalUUID) implements CustomPacketPayload {
    public static final Type<ServerBoundRecallAnimalPacket> TYPE = new Type<>(loc("recall_animal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerBoundRecallAnimalPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ServerBoundRecallAnimalPacket::pos,
            UUIDUtil.STREAM_CODEC,
            ServerBoundRecallAnimalPacket::animalUUID,
            ServerBoundRecallAnimalPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundRecallAnimalPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Level level = player.level();
                if (level.getBlockEntity(packet.pos()) instanceof AnimalHomeBlockEntity animalHomeBlockEntity) {
                    animalHomeBlockEntity.recallAnimal((ServerLevel) level, packet.animalUUID(), false);
                }
            }
        });
    }

}