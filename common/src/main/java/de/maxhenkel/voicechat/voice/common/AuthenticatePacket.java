package de.maxhenkel.voicechat.voice.common;

import net.minecraft.network.PacketBuffer;

import javax.annotation.Nullable;
import java.util.UUID;

public class AuthenticatePacket implements Packet<AuthenticatePacket> {

    @Nullable
    private UUID playerUUID;
    @Nullable
    private Secret secret;

    public AuthenticatePacket() {

    }

    /**
     * Compatibility version 20 (voicechat 2.6.x) authenticates with the player UUID and the secret
     */
    public AuthenticatePacket(UUID playerUUID, Secret secret) {
        this.playerUUID = playerUUID;
        this.secret = secret;
    }

    @Override
    public AuthenticatePacket fromBytes(PacketBuffer buf) {
        return new AuthenticatePacket();
    }

    @Override
    public void toBytes(PacketBuffer buf) {
        if (playerUUID != null && secret != null) {
            buf.writeUniqueId(playerUUID);
            secret.toBytes(buf);
        }
    }
}
