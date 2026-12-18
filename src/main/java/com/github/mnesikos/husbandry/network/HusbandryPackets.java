package com.github.mnesikos.husbandry.network;

import com.github.mnesikos.husbandry.Husbandry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Husbandry.MOD_ID)
public class HusbandryPackets {
    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                ServerBoundOpenAssignAnimalsMenuPacket.TYPE,
                ServerBoundOpenAssignAnimalsMenuPacket.STREAM_CODEC,
                ServerBoundOpenAssignAnimalsMenuPacket::handle
        );

        registrar.playToServer(
                ServerBoundOpenAnimalHomeMenuPacket.TYPE,
                ServerBoundOpenAnimalHomeMenuPacket.STREAM_CODEC,
                ServerBoundOpenAnimalHomeMenuPacket::handle
        );

        registrar.playToServer(
                ServerBoundRenameAnimalHomePacket.TYPE,
                ServerBoundRenameAnimalHomePacket.STREAM_CODEC,
                ServerBoundRenameAnimalHomePacket::handle
        );

        registrar.playToServer(
                ServerBoundAssignAnimalPacket.TYPE,
                ServerBoundAssignAnimalPacket.STREAM_CODEC,
                ServerBoundAssignAnimalPacket::handle
        );
        registrar.playToServer(
                ServerBoundUnassignAnimalPacket.TYPE,
                ServerBoundUnassignAnimalPacket.STREAM_CODEC,
                ServerBoundUnassignAnimalPacket::handle
        );
        registrar.playToServer(
                ServerBoundRecallAnimalPacket.TYPE,
                ServerBoundRecallAnimalPacket.STREAM_CODEC,
                ServerBoundRecallAnimalPacket::handle
        );


    }

    public static <MSG extends CustomPacketPayload> void sendToServer(MSG message) {
        PacketDistributor.sendToServer(message);
    }

    public static <MSG extends CustomPacketPayload> void sendToPlayer(MSG message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }
}