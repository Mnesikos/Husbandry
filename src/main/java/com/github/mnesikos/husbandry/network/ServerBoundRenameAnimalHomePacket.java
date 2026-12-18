package com.github.mnesikos.husbandry.network;

import com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static com.github.mnesikos.husbandry.Husbandry.loc;


public record ServerBoundRenameAnimalHomePacket(BlockPos pos, String name) implements CustomPacketPayload {
    public static final Type<ServerBoundRenameAnimalHomePacket> TYPE = new Type<>(loc("rename_animal_home"));

    public static final StreamCodec<FriendlyByteBuf, ServerBoundRenameAnimalHomePacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ServerBoundRenameAnimalHomePacket::pos,
            ByteBufCodecs.STRING_UTF8,
            ServerBoundRenameAnimalHomePacket::name,
            ServerBoundRenameAnimalHomePacket::new
    );

    @Override
    public Type<ServerBoundRenameAnimalHomePacket> type() {
        return TYPE;
    }

    public static void handle(ServerBoundRenameAnimalHomePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ServerLevel level = player.serverLevel();
                if (level.isLoaded(packet.pos())) {
                    BlockEntity cafeManager = level.getBlockEntity(packet.pos());
                    if (cafeManager instanceof AnimalHomeBlockEntity animalHomeBlockEntity) {
                        animalHomeBlockEntity.setName(packet.name());
                    }
                }
            }
        });
    }
}