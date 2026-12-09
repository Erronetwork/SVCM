package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.Voicechat;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;

/**
 * Packets are carried as plain custom payloads and received through Forge's own
 * EventNetworkChannel. This doesn't need Mixin, which isn't shipped with
 * Forge 1.14.4 (without it the payloads were never delivered).
 */
public class ForgeNetManager extends NetManager {

    private static final String PROTOCOL = "1";

    @Override
    public <T extends Packet<T>> Channel<T> registerReceiver(Class<T> packetType, boolean toClient, boolean toServer) {
        ClientServerChannel<T> channel = new ClientServerChannel<>();
        try {
            T identifierPacket = packetType.getDeclaredConstructor().newInstance();
            ResourceLocation id = identifierPacket.getIdentifier();
            NetworkRegistry.newEventChannel(id, () -> PROTOCOL, v -> true, v -> true)
                    .registerObject(new Receiver<>(packetType, channel, toClient, toServer));
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not register voice chat payload receiver for " + packetType.getName(), e);
        }
        return channel;
    }

    @OnlyIn(Dist.CLIENT)
    private static <T extends Packet<T>> void onClientPacket(ClientServerChannel<T> channel, T packet) {
        channel.onClientPacket(Minecraft.getInstance(), Minecraft.getInstance().getConnection(), packet);
    }

    public static class Receiver<T extends Packet<T>> {

        private final Class<T> packetType;
        private final ClientServerChannel<T> channel;
        private final boolean toClient;
        private final boolean toServer;

        public Receiver(Class<T> packetType, ClientServerChannel<T> channel, boolean toClient, boolean toServer) {
            this.packetType = packetType;
            this.channel = channel;
            this.toClient = toClient;
            this.toServer = toServer;
        }

        /**
         * Payload sent by a client, received on the server
         */
        @SubscribeEvent
        public void onServerReceive(NetworkEvent.ClientCustomPayloadEvent event) {
            NetworkEvent.Context ctx = event.getSource().get();
            ctx.setPacketHandled(true);
            if (!toServer) {
                return;
            }
            ServerPlayerEntity player = ctx.getSender();
            if (player == null) {
                return;
            }
            T packet;
            try {
                packet = packetType.getDeclaredConstructor().newInstance();
                packet.fromBytes(new PacketBuffer(event.getPayload().copy()));
            } catch (Exception e) {
                Voicechat.LOGGER.debug("Failed to parse packet", e);
                ctx.enqueueWork(() -> player.connection.disconnect(new TranslationTextComponent("disconnect.genericReason", "Failed to parse packet")));
                return;
            }
            ctx.enqueueWork(() -> {
                try {
                    if (!Voicechat.SERVER.isCompatible(player) && !packetType.equals(RequestSecretPacket.class)) {
                        return;
                    }
                    channel.onServerPacket(player.server, player, player.connection, packet);
                } catch (Exception e) {
                    Voicechat.LOGGER.error("Failed to process packet", e);
                }
            });
        }

        /**
         * Payload sent by the server, received on the client
         */
        @SubscribeEvent
        public void onClientReceive(NetworkEvent.ServerCustomPayloadEvent event) {
            NetworkEvent.Context ctx = event.getSource().get();
            ctx.setPacketHandled(true);
            if (!toClient) {
                return;
            }
            T packet;
            try {
                packet = packetType.getDeclaredConstructor().newInstance();
                packet.fromBytes(new PacketBuffer(event.getPayload().copy()));
            } catch (Exception e) {
                Voicechat.LOGGER.error("Failed to process packet", e);
                return;
            }
            ctx.enqueueWork(() -> {
                try {
                    onClientPacket(channel, packet);
                } catch (Exception e) {
                    Voicechat.LOGGER.error("Failed to process packet", e);
                }
            });
        }
    }
}
