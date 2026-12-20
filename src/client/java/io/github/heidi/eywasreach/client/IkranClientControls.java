package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.IkranEntity;
import io.github.heidi.eywasreach.IkranFlightPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class IkranClientControls {
    private static boolean key(MinecraftClient c, int code) { return InputUtil.isKeyPressed(c.getWindow().getHandle(), code); }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) return;
            if (client.player.getVehicle() instanceof IkranEntity ik) {
                float fwd = (key(client, GLFW.GLFW_KEY_W) ? 1.0f : 0.0f) - (key(client, GLFW.GLFW_KEY_S) ? 0.8f : 0.0f);
                float turn = (key(client, GLFW.GLFW_KEY_D) ? 1.0f : 0.0f) - (key(client, GLFW.GLFW_KEY_A) ? 1.0f : 0.0f);
                float strafe = (key(client, GLFW.GLFW_KEY_Q) ? 1.0f : 0.0f) - (key(client, GLFW.GLFW_KEY_E) ? 1.0f : 0.0f);
                float vert = (key(client, GLFW.GLFW_KEY_SPACE) ? 1.0f : 0.0f) - (key(client, GLFW.GLFW_KEY_LEFT_CONTROL) ? 1.0f : 0.0f);
                float yaw = client.player.getYaw() + turn * 4.0f;
                client.player.setYaw(yaw); ik.setYaw(yaw); ik.setBodyYaw(yaw); ik.setHeadYaw(yaw);
                double yr = Math.toRadians(yaw), pr = Math.toRadians(client.player.getPitch()), hc = Math.cos(pr);
                ik.setVelocity(new Vec3d((-Math.sin(yr)*fwd*hc + Math.cos(yr)*strafe)*0.9, (-Math.sin(pr)*fwd*0.9) + vert*0.7, (Math.cos(yr)*fwd*hc + Math.sin(yr)*strafe)*0.9));
                ClientPlayNetworking.send(new IkranFlightPayload(fwd, strafe, yaw, client.player.getPitch(), vert));
            }
        });
    }
}
