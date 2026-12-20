package io.github.heidi.eywasreach;

import net.minecraft.block.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import java.util.Random;

public class MotherTreeBuilder {
    public static void buildMotherTree(ServerWorld world) {
        if (world.getBlockState(new BlockPos(0, 125, 0)).isOf(EywasReachBlocks.MOTHER_TREE_BARK)) return;
        Random rng = new Random(2026L);
        BlockPos o = new BlockPos(0, 120, 0);
        buildIslandAndWaterfalls(world, o, rng);
        buildTrunkAndRoots(world, o, rng);
        buildCanopyAndHuts(world, o, rng);
    }

    private static void buildIslandAndWaterfalls(ServerWorld world, BlockPos o, Random rng) {
        for (int x = -34; x <= 34; x++) {
            for (int z = -34; z <= 34; z++) {
                double dist = Math.hypot(x, z);
                double edge = 34 + Math.sin(x * 0.25) * 2.0 + Math.cos(z * 0.25) * 2.0;
                if (dist > edge) continue;
                int bot = (int) (120 - (1.0 - (dist / edge) * (dist / edge)) * 28 - rng.nextInt(3));
                for (int y = bot; y <= 120; y++) {
                    BlockState st = (y == 120) ? EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState()
                        : (y >= 117) ? Blocks.DIRT.getDefaultState()
                        : ((x + y + z) % 19 == 0) ? EywasReachBlocks.GLOWING_ROOT_WOOD.getDefaultState()
                        : Blocks.STONE.getDefaultState();
                    world.setBlockState(o.add(x, y - 120, z), st, 2);
                }
                if (dist > 14 && dist < edge - 3 && rng.nextInt(25) == 0)
                    world.setBlockState(o.add(x, 1, z), EywasReachBlocks.BIOLUMINESCENT_MUSHROOM.getDefaultState(), 2);
            }
        }
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] d : dirs) {
            for (int s = 12; s <= 36; s++) {
                for (int w = -2; w <= 2; w++) {
                    world.setBlockState(o.add(d[0]*s + d[1]*w, 0, d[1]*s + d[0]*w), Blocks.WATER.getDefaultState(), 2);
                    world.setBlockState(o.add(d[0]*s + d[1]*w, 1, d[1]*s + d[0]*w), Blocks.AIR.getDefaultState(), 2);
                }
            }
        }
    }

    private static void buildTrunkAndRoots(ServerWorld world, BlockPos o, Random rng) {
        for (int r = 0; r < 12; r++) {
            double ang = (2.0 * Math.PI * r) / 12.0;
            for (int h = 0; h <= 34; h++) {
                double p = h / 34.0;
                double reach = (1.0 - p) * 24.0 + 6.0;
                int cx = (int) Math.round(Math.cos(ang + Math.sin(p * 3.0) * 0.25) * reach);
                int cz = (int) Math.round(Math.sin(ang + Math.sin(p * 3.0) * 0.25) * reach);
                fillSphere(world, o.add(cx, h, cz), (int) ((1.0 - p) * 3.5 + 2.0), rng);
            }
        }
        for (int h = 0; h <= 140; h++) {
            double p = h / 140.0;
            double tx = Math.sin(p * Math.PI * 2.2) * 5.5;
            double tz = Math.cos(p * Math.PI * 2.2) * 5.5;
            double rad = 11.0 - p * 4.5 + Math.sin(h * 0.15) * 0.8;
            int ri = (int) Math.ceil(rad);
            for (int dx = -ri; dx <= ri; dx++) {
                for (int dz = -ri; dz <= ri; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= rad) {
                        BlockState st = (d > rad - 1.3 && (h + dx * 2 + dz) % 9 == 0)
                            ? EywasReachBlocks.GLOWING_ROOT_WOOD.getDefaultState()
                            : EywasReachBlocks.MOTHER_TREE_BARK.getDefaultState();
                        world.setBlockState(o.add((int) tx + dx, h, (int) tz + dz), st, 2);
                    }
                }
            }
        }
    }

    private static void fillSphere(ServerWorld world, BlockPos c, int r, Random rng) {
        for (int dx = -r; dx <= r; dx++)
            for (int dy = -r; dy <= r; dy++)
                for (int dz = -r; dz <= r; dz++)
                    if (dx*dx + dy*dy + dz*dz <= r*r)
                        world.setBlockState(c.add(dx, dy, dz), (rng.nextInt(7) == 0)
                            ? EywasReachBlocks.GLOWING_ROOT_WOOD.getDefaultState()
                            : EywasReachBlocks.MOTHER_TREE_BARK.getDefaultState(), 2);
    }

    private static void buildCanopyAndHuts(ServerWorld world, BlockPos o, Random rng) {
        for (int b = 0; b < 16; b++) {
            double ang = (2.0 * Math.PI * b) / 16.0 + (b % 2) * 0.18;
            int sy = 115 + (b % 4) * 8, len = 34 + (b % 3) * 8, ex = 0, ey = sy, ez = 0;
            for (int s = 0; s <= len; s++) {
                double t = s / (double) len;
                ex = (int) Math.round(Math.cos(ang + Math.sin(t * 2.5) * 0.22) * s);
                ez = (int) Math.round(Math.sin(ang + Math.sin(t * 2.5) * 0.22) * s);
                ey = sy + (int) Math.round(Math.sin(t * Math.PI * 0.65) * 26.0);
                fillSphere(world, o.add(ex, ey, ez), Math.max(2, (int) ((1.0 - t) * 4.2)), rng);
            }
            buildCloud(world, o.add(ex, ey + 3, ez), 21 + (b % 3) * 4, rng);
        }
        buildCloud(world, o.add(0, 162, 0), 22, rng);

        int[] tiers = {55, 82, 108};
        for (int t = 0; t < tiers.length; t++) {
            int hy = tiers[t], outerR = 21 + t * 2;
            for (int dx = -outerR; dx <= outerR; dx++) {
                for (int dz = -outerR; dz <= outerR; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d >= 10 && d <= outerR) {
                        world.setBlockState(o.add(dx, hy, dz), Blocks.SPRUCE_PLANKS.getDefaultState(), 2);
                        for (int c = 1; c <= 5; c++) world.setBlockState(o.add(dx, hy + c, dz), Blocks.AIR.getDefaultState(), 2);
                        if (d >= outerR - 1.1) world.setBlockState(o.add(dx, hy + 1, dz), Blocks.SPRUCE_FENCE.getDefaultState(), 2);
                    }
                }
            }
            for (int h = 0; h < 4; h++) {
                double ha = (Math.PI * 0.5 * h) + t * 0.4;
                buildHut(world, o.add((int) (Math.cos(ha) * 16), hy + 1, (int) (Math.sin(ha) * 16)));
            }
        }
    }

    private static void buildCloud(ServerWorld world, BlockPos c, int r, Random rng) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -5; dy <= 6; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if ((dx*dx + dz*dz) / (double)(r*r) + (dy*dy) / 36.0 <= 1.0) {
                        BlockState leaf = ((dx + dy + dz + rng.nextInt(3)) % 2 == 0)
                            ? EywasReachBlocks.SPIRIT_LEAVES_CYAN.getDefaultState()
                            : EywasReachBlocks.SPIRIT_LEAVES_MAGENTA.getDefaultState();
                        world.setBlockState(c.add(dx, dy, dz), leaf, 2);
                        if (dy <= -3 && rng.nextInt(5) == 0) {
                            for (int t = 1; t <= 20 + rng.nextInt(18); t++) {
                                BlockPos tp = c.add(dx, dy - t, dz);
                                if (world.getBlockState(tp).isAir())
                                    world.setBlockState(tp, EywasReachBlocks.HANGING_SPIRIT_TENDRIL.getDefaultState(), 2);
                                else break;
                            }
                        }
                    }
                }
            }
        }
    }

    private static void buildHut(ServerWorld world, BlockPos f) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 4) {
                    for (int y = 0; y <= 4; y++) {
                        boolean wall = d >= 2.9 && y < 3 && !(dz == 4 && Math.abs(dx) <= 1 && y < 2);
                        boolean roof = y >= 3 && d <= 4 - (y - 3) * 1.3;
                        BlockState st = roof ? EywasReachBlocks.SPIRIT_LEAVES_CYAN.getDefaultState()
                            : wall ? Blocks.STRIPPED_SPRUCE_WOOD.getDefaultState() : Blocks.AIR.getDefaultState();
                        world.setBlockState(f.add(dx, y, dz), st, 2);
                    }
                }
            }
        }
        world.setBlockState(f.add(0, 3, 0), Blocks.SOUL_LANTERN.getDefaultState(), 2);
        world.setBlockState(f.add(-2, 0, -1), Blocks.CHEST.getDefaultState(), 2);
    }
}
