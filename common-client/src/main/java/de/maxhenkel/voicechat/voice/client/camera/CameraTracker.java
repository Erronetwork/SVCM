package de.maxhenkel.voicechat.voice.client.camera;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.plugins.ClientPluginManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class CameraTracker {

    private final Minecraft minecraft;
    private volatile CameraState state;

    public CameraTracker() {
        minecraft = Minecraft.getInstance();
        state = CameraState.INITIAL;
        ClientCompatibilityManager.INSTANCE.onRenderTick(this::update);
    }

    private void update() {
        CameraState cameraState = ClientPluginManager.instance().onUpdateCameraPosition();
        if (cameraState != null) {
            state = cameraState;
            return;
        }

        ActiveRenderInfo camera = minecraft.gameRenderer.getActiveRenderInfo();
        ClientPlayerEntity player = minecraft.player;
        if (!camera.isValid() || player == null) {
            state = CameraState.INITIAL;
            return;
        }
        Entity cameraEntity = minecraft.getRenderViewEntity();
        state = new CameraState(
                camera.getProjectedView(),
                camera.getLookDirection(),
                camera.getUpDirection(),
                camera.getYaw(),
                player.getUniqueID(),
                player.getEyePosition(1F),
                cameraEntity == null ? null : cameraEntity.getUniqueID(),
                player.isSpectator()
        );
    }

    public CameraState getState() {
        return state;
    }

}
