package io.github.heidi.eywasreach;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import java.util.*;

public class IkranMountManager {
    public static final EntityType<IkranEntity> IKRAN_TYPE = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(EywaSReach.MOD_ID, "ikran"),
        EntityType.Builder.create(IkranEntity::new, SpawnGroup.CREATURE).dimensions(5.5f, 3.5f).build()
    );
    private static final Map<UUID, Vec3d> VEL_MAP = new HashMap<>();
    private static final String[] NAMES = {
        "§dHot Pink Ikran", "§bElectric Cyan Ikran", "§5Biolume Violet Ikran",
        "§eSolar Gold Ikran", "§aEmerald Ikran", "§cSunset Coral Ikran"
    };

    public static void init() {
        FabricDefaultAttributeRegistry.register(IKRAN_TYPE, IkranEntity.createIkranAttributes());
        PayloadTypeRegistry.playC2S().register(IkranFlightPayload.ID, IkranFlightPayload.CODEC);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            double t = server.getTicks() * 0.008;
            for (ServerWorld w : server.getWorlds()) {
                int i = 0;
                for (IkranEntity ik : w.getEntitiesByType(IKRAN_TYPE, e -> true)) {
                    ik.extinguish(); ik.fallDistance = 0.0f;
                    if (ik.hasPassengers()) {
                        ik.setNoGravity(true);
                        ik.setVelocity(VEL_MAP.getOrDefault(ik.getUuid(), Vec3d.ZERO));
                        ik.velocityModified = true;
                    } else if (ik.getCommandTags().contains("eywas_ambient")) {
                        ik.setNoGravity(true);
                        double r = 65.0 + (i % 9) * 18.0;
                        double sp = (i % 2 == 0 ? 1.0 : -1.0) * (0.32 + (i % 4) * 0.05);
                        double a = t * sp + i * 0.72;
                        float yaw = (float) Math.toDegrees(Math.atan2(-Math.sin(a) * sp, Math.cos(a) * sp));
                        ik.refreshPositionAndAngles(Math.cos(a) * r, 115.0 + (i % 8) * 9.0, Math.sin(a) * r, yaw, 0.0f);
                        ik.setBodyYaw(yaw); ik.setHeadYaw(yaw);
                    } else {
                        ik.setNoGravity(true);
                        ik.setVelocity(Vec3d.ZERO);
                        ik.velocityModified = true;
                    }
                    i++;
                }
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(IkranFlightPayload.ID, (payload, context) -> {
            ServerPlayerEntity p = context.player();
            context.server().execute(() -> {
                if (p.getVehicle() instanceof IkranEntity ik) {
                    ik.setYaw(payload.yaw()); ik.setBodyYaw(payload.yaw()); ik.setHeadYaw(payload.yaw());
                    ik.setPitch(payload.pitch() * 0.45f);
                    double yr = Math.toRadians(payload.yaw()), pr = Math.toRadians(payload.pitch()), hc = Math.cos(pr);
                    VEL_MAP.put(ik.getUuid(), new Vec3d(
                        (-Math.sin(yr)*payload.forward()*hc + Math.cos(yr)*payload.strafe())*0.9,
                        (-Math.sin(pr)*payload.forward()*0.9) + payload.vertical()*0.7,
                        (Math.cos(yr)*payload.forward()*hc + Math.sin(yr)*payload.strafe())*0.9));
                }
            });
        });
    }

    public static void spawnIkranFlock(ServerWorld w, BlockPos c) {
        for (IkranEntity old : w.getEntitiesByType(IKRAN_TYPE, e -> true)) old.discard();
        int[][] m = {{-12,2,-10},{12,2,-10},{0,2,-15}};
        for (int i = 0; i < m.length; i++) {
            spawnOne(w, new Vec3d(c.getX()+m[i][0], c.getY()+m[i][1], c.getZ()+m[i][2]), false, i);
        }
        for (int i = 0; i < 48; i++) {
            spawnOne(w, new Vec3d(65+i*4, 115+(i%8)*9, 0), true, i % 6);
        }
    }

    private static void spawnOne(ServerWorld w, Vec3d pos, boolean ambient, int variant) {
        IkranEntity ik = IKRAN_TYPE.create(w);
        if (ik != null) {
            ik.setVariant(variant % 6);
            ik.refreshPositionAndAngles(pos.x, pos.y, pos.z, 180f, 0f);
            if (ambient) ik.addCommandTag("eywas_ambient");
            else { ik.setCustomName(Text.literal(NAMES[variant % 6])); ik.setCustomNameVisible(true); }
            ik.setPersistent();
            w.spawnEntity(ik);
        }
    }
}
