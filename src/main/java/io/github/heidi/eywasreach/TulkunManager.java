package io.github.heidi.eywasreach;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import java.util.List;

public class TulkunManager {
    public static final EntityType<TulkunEntity> TULKUN_TYPE = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(EywaSReach.MOD_ID, "tulkun"),
        EntityType.Builder.create(TulkunEntity::new, SpawnGroup.MISC).dimensions(11.0f, 5.0f).build()
    );
    private static final List<String> NAMES = List.of(
        "§bBiolume Cyan Tulkun", "§dSpirit Magenta Tulkun", "§5Deep Amethyst Tulkun",
        "§aEmerald Reef Tulkun", "§eSolar Amber Tulkun", "§fPearl Spirit Tulkun"
    );

    public static void init() {
        FabricDefaultAttributeRegistry.register(TULKUN_TYPE, TulkunEntity.createTulkunAttributes());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long ticks = server.getTicks();
            for (ServerWorld w : server.getWorlds()) {
                if (!w.getRegistryKey().getValue().equals(Identifier.of(EywaSReach.MOD_ID, "pandora"))) {
                    for (TulkunEntity stray : w.getEntitiesByType(TULKUN_TYPE, e -> true)) stray.discard();
                    continue;
                }
                for (ServerPlayerEntity p : w.getPlayers()) {
                    if (p.isSubmergedInWater() || p.getVehicle() instanceof TulkunEntity) {
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 220, 0, true, false, false));
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.CONDUIT_POWER, 40, 0, true, false, false));
                    } else {
                        StatusEffectInstance nv = p.getStatusEffect(StatusEffects.NIGHT_VISION);
                        if (nv != null && nv.isAmbient() && !nv.shouldShowIcon()) p.removeStatusEffect(StatusEffects.NIGHT_VISION);
                    }
                }
                var pod = w.getEntitiesByType(TULKUN_TYPE, e -> true);
                if (ticks % 20 == 0 && !w.getPlayers().isEmpty() && pod.size() < 20) {
                    long babies = pod.stream().filter(TulkunEntity::isTulkunBaby).count();
                    for (int n = 0; n < 5; n++) spawnInWater(w, w.getPlayers().get(0).getBlockPos(), babies + n < 4);
                }
                tickPod(w, ticks, pod);
            }
        });
    }

    private static void spawnInWater(ServerWorld w, BlockPos base, boolean baby) {
        for (int attempt = 0; attempt < 90; attempt++) {
            int dx = (w.random.nextBoolean() ? 1 : -1) * (14 + w.random.nextInt(85));
            int dz = (w.random.nextBoolean() ? 1 : -1) * (14 + w.random.nextInt(85));
            BlockPos check = base.add(dx, w.random.nextInt(70) - 50, dz);
            if (w.getBlockState(check).isOf(Blocks.WATER) && w.getBlockState(check.down()).isOf(Blocks.WATER)) {
                TulkunEntity tk = TULKUN_TYPE.create(w);
                if (tk != null) {
                    int v = w.random.nextInt(6);
                    tk.setVariant(v);
                    tk.setTulkunBaby(baby);
                    tk.refreshPositionAndAngles(check.getX() + 0.5, check.getY() - 1.0, check.getZ() + 0.5, w.random.nextFloat() * 360f, 0f);
                    tk.setCustomName(Text.literal(baby ? "§dBaby Tulkun Calf" : NAMES.get(v)));
                    tk.setCustomNameVisible(true);
                    tk.setPersistent();
                    w.spawnEntity(tk);
                }
                return;
            }
        }
    }

    private static void tickPod(ServerWorld w, long ticks, List<? extends TulkunEntity> pod) {
        int idx = 0;
        for (TulkunEntity tk : pod) {
            tk.extinguish();
            BlockPos bp = tk.getBlockPos();
            double defaultVy = (!w.getBlockState(bp.up()).isOf(Blocks.WATER) || (tk.isTulkunBaby() && !w.getBlockState(bp.up(2)).isOf(Blocks.WATER))) ? -0.15 : 0.0;

            if (tk.getFirstPassenger() instanceof ServerPlayerEntity rider) {
                float yaw = rider.getYaw();
                float pitch = rider.getPitch();
                tk.setYaw(yaw); tk.setBodyYaw(yaw); tk.setHeadYaw(yaw);
                tk.setPitch(pitch * 0.45f);
                double yr = Math.toRadians(yaw);
                double pr = Math.toRadians(pitch);
                double fwd = Math.abs(rider.forwardSpeed) > 0.05f ? Math.signum(rider.forwardSpeed) * 0.48 : 0.16;
                double strafe = Math.abs(rider.sidewaysSpeed) > 0.05f ? Math.signum(rider.sidewaysSpeed) * 0.28 : 0.0;
                double vx = (-Math.sin(yr) * Math.cos(pr) * fwd) + (Math.cos(yr) * strafe);
                double vz = (Math.cos(yr) * Math.cos(pr) * fwd) + (Math.sin(yr) * strafe);
                double vy = (-Math.sin(pr) * fwd) ;
                if (!w.getBlockState(bp.up()).isOf(Blocks.WATER) && vy > 0) vy = 0.0;
                if (!w.getBlockState(bp.down()).isOf(Blocks.WATER) && vy < 0) vy = 0.0;
                Vec3d next = tk.getPos().add(vx * 2.0, vy * 2.0, vz * 2.0);
                if (w.getBlockState(BlockPos.ofFloored(next)).isOf(Blocks.WATER)) {
                    tk.setVelocity(vx, vy, vz);
                } else {
                    tk.setVelocity(0.0, vy, 0.0);
                }
                tk.velocityModified = true;
            } else {
                float targetYaw = tk.getYaw() + (idx % 2 == 0 ? 0.55f : -0.55f);
                tk.setYaw(targetYaw); tk.setBodyYaw(targetYaw); tk.setHeadYaw(targetYaw);
                tk.setPitch(0.0f);
                double yr = Math.toRadians(targetYaw);
                double swimSpeed = tk.isTulkunBaby() ? 0.19 : 0.14;
                Vec3d fwd = new Vec3d(-Math.sin(yr) * swimSpeed, defaultVy, Math.cos(yr) * swimSpeed);
                if (w.getBlockState(BlockPos.ofFloored(tk.getPos().add(fwd.multiply(16.0)))).isOf(Blocks.WATER)) tk.setVelocity(fwd);
                else { tk.setYaw(targetYaw + 140f); tk.setVelocity(0.0, defaultVy, 0.0); }
                tk.velocityModified = true;
            }
            if ((ticks + idx * 37) % 140 == 0) {
                w.spawnParticles(ParticleTypes.BUBBLE_POP, tk.getX(), tk.getY() + 1.5, tk.getZ(), 14, 1.2, 0.8, 1.2, 0.05);
                tk.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, 0.45f, tk.isTulkunBaby() ? 1.15f : 0.5f);
            }
            idx++;
        }
    }
}
