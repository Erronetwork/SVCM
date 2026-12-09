package de.maxhenkel.voicechat.voice.common;

import net.minecraft.network.PacketBuffer;

public class AuthenticateAckPacket implements Packet<AuthenticateAckPacket> {

    private byte[] nonce;

    public AuthenticateAckPacket(byte[] nonce) {
        this.nonce = nonce;
    }

    public AuthenticateAckPacket() {

    }

    public byte[] getNonce() {
        return nonce;
    }

    @Override
    public AuthenticateAckPacket fromBytes(PacketBuffer buf) {
        AuthenticateAckPacket packet = new AuthenticateAckPacket();
        // Compatibility version 20 has no nonce
        packet.nonce = new byte[Math.min(NetworkMessage.NONCE_SIZE_BYTES, buf.readableBytes())];
        buf.readBytes(packet.nonce);
        return packet;
    }

    @Override
    public void toBytes(PacketBuffer buf) {
        buf.writeBytes(nonce);
    }
}
