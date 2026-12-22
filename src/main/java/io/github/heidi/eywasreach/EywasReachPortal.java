package io.github.heidi.eywasreach;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.world.Heightmap;
import java.util.*;

public class EywasReachPortal {
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            ServerWorld w = p.getServerWorld();
            if (w.getRegistryKey() != EywasReachDimension.PANDORA_KEY) {
                BlockPos ground = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockPos().add(7, 0, 0));
                buildEywaBirchPortal(w, ground);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long tick = server.getTicks();
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                ServerWorld w = p.getServerWorld();
                emitParticles(w, p.getBlockPos());
                if (tick - COOLDOWN.getOrDefault(p.getUuid(), -200L) < 60) continue;
                if (!touchingPortal(w, p)) continue;
                COOLDOWN.put(p.getUuid(), tick);
                p.sendMessage(Text.literal("§bConnecting to Eywa... Generating Pandora (please wait ~60s)..."), true);
                p.sendMessage(Text.literal("§b[Eywa's Reach] §fConnecting to Eywa... Generating Pandora realm, please wait ~60 seconds!"), false);
                w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.PLAYERS, 0.8f, 1.3f);
                teleportPlayer(server, p, w);
            }
        });
    }

    private static boolean touchingPortal(ServerWorld w, ServerPlayerEntity p) {
        Box b = p.getBoundingBox().expand(0.75);
        for (BlockPos pos : BlockPos.iterate(BlockPos.ofFloored(b.minX, b.minY - 0.5, b.minZ), BlockPos.ofFloored(b.maxX, b.maxY + 0.5, b.maxZ))) {
            if (w.getBlockState(pos).isOf(EywasReachBlocks.PANDORA_PORTAL_BLOCK)) return true;
        }
        return false;
    }

    private static void teleportPlayer(MinecraftServer server, ServerPlayerEntity p, ServerWorld w) {
        if (w.getRegistryKey() != EywasReachDimension.PANDORA_KEY) {
            ServerWorld pandora = server.getWorld(EywasReachDimension.PANDORA_KEY);
            if (pandora != null) {
                MotherTreeBuilder.buildMotherTree(pandora);
                PandoraWorldPopulator.populateValleyAndSky(pandora);
                int sy = 63;
                clearOpenArrival(pandora, new BlockPos(0, sy, 56));
                IkranMountManager.spawnIkranFlock(pandora, new BlockPos(0, sy, 56));
                buildEywaBirchPortal(pandora, new BlockPos(11, sy, 56));
                p.teleport(pandora, 0.5, sy + 0.5, 56.5, Set.of(), 180.0f, -20.0f);
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 60, 0, false, false));
            }
        } else {
            ServerWorld overworld = server.getOverworld();
            BlockPos sp = overworld.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, overworld.getSpawnPos());
            clearOpenArrival(overworld, sp);
            p.teleport(overworld, sp.getX() + 0.5, sp.getY() + 0.5, sp.getZ() + 0.5, Set.of(), p.getYaw(), p.getPitch());
        }
    }

    private static void clearOpenArrival(ServerWorld w, BlockPos c) {
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                w.setBlockState(c.add(dx, -2, dz), Blocks.STONE.getDefaultState(), 2);
                w.setBlockState(c.add(dx, -1, dz), EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState(), 2);
                for (int dy = 0; dy <= 28; dy++) {
                    w.setBlockState(c.add(dx, dy, dz), Blocks.AIR.getDefaultState(), 2);
                }
            }
        }
    }

    private static void emitParticles(ServerWorld w, BlockPos c) {
        for (BlockPos pos : BlockPos.iterateOutwards(c, 12, 6, 12))
            if (w.getBlockState(pos).isOf(EywasReachBlocks.PANDORA_PORTAL_BLOCK) && w.random.nextInt(3) == 0) {
                w.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0.4, 0.5, 0.4, 0.02);
                w.spawnParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2, 0.5, 0.6, 0.5, 0.05);
            }
    }

    public static void buildEywaBirchPortal(ServerWorld w, BlockPos g) {
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            w.setBlockState(g.add(dx, -1, dz), EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState(), 2);
            for (int dy = 0; dy <= 9; dy++) w.setBlockState(g.add(dx, dy, dz), Blocks.AIR.getDefaultState(), 2);
        }
        for (int y = 0; y <= 6; y++) for (int dx = -1; dx <= 1; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean outer = Math.abs(dx) == 1 || Math.abs(dz) == 2 || y >= 4;
            if (outer) w.setBlockState(g.add(dx, y, dz), (y % 2 == 0) ? Blocks.BIRCH_LOG.getDefaultState() : Blocks.STRIPPED_BIRCH_WOOD.getDefaultState(), 2);
        }
        for (int z = -1; z <= 1; z++) {
            w.setBlockState(g.add(0, -1, z), Blocks.SEA_LANTERN.getDefaultState(), 2);
            for (int y = 0; y <= 3; y++) {
                w.setBlockState(g.add(0, y, z), EywasReachBlocks.PANDORA_PORTAL_BLOCK.getDefaultState(), 2);
                w.setBlockState(g.add(-1, y, z), Blocks.AIR.getDefaultState(), 2);
                w.setBlockState(g.add(1, y, z), Blocks.AIR.getDefaultState(), 2);
            }
        }
        for (int dx = -2; dx <= 2; dx += 4) for (int dz = -3; dz <= 3; dz += 6) {
            w.setBlockState(g.add(dx, 0, dz), Blocks.BIRCH_WOOD.getDefaultState(), 2);
            w.setBlockState(g.add(dx, 1, dz), EywasReachBlocks.BIOLUMINESCENT_MUSHROOM.getDefaultState(), 2);
        }
        for (int dx = -4; dx <= 4; dx++) for (int dy = 6; dy <= 9; dy++) for (int dz = -4; dz <= 4; dz++) {
            if (Math.hypot(dx, dz) + Math.abs(dy - 7) * 0.9 <= 4.3) {
                BlockPos lp = g.add(dx, dy, dz);
                w.setBlockState(lp, ((dx + dy + dz) % 2 == 0) ? EywasReachBlocks.SPIRIT_LEAVES_CYAN.getDefaultState() : EywasReachBlocks.SPIRIT_LEAVES_MAGENTA.getDefaultState(), 2);
                if (dy == 6 && Math.abs(dx) >= 2 && (dx + dz) % 2 == 0) {
                    w.setBlockState(lp.down(1), EywasReachBlocks.HANGING_SPIRIT_TENDRIL.getDefaultState(), 2);
                    w.setBlockState(lp.down(2), EywasReachBlocks.HANGING_SPIRIT_TENDRIL.getDefaultState(), 2);
                }
            }
        }
        w.playSound(null, g, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0f, 1.1f);
    }
}
