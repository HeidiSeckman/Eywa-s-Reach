package io.github.heidi.eywasreach;

import net.minecraft.block.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import java.util.*;

public class PandoraWorldPopulator {
    public static int findBottomSurfaceY(ServerWorld w, int x, int z) {
        for (int y = 55; y <= 105; y++) {
            BlockPos p = new BlockPos(x, y, z);
            if (w.getBlockState(p).isSolidBlock(w, p) && w.getBlockState(p.up()).isAir() && w.getBlockState(p.up(2)).isAir()) return y + 1;
        }
        return 62;
    }

    public static void populateValleyAndSky(ServerWorld w) {
        if (w.getBlockState(new BlockPos(0, 95, 0)).isOf(Blocks.STONE)) return;
        Random rng = new Random(774411L);
        for (int y = 50; y <= 118; y++) {
            double rad = 22.0 + ((118.0 - y) / 68.0) * 25.0;
            int ri = (int) Math.ceil(rad + 3);
            for (int x = -ri; x <= ri; x++) for (int z = -ri; z <= ri; z++) {
                double d = Math.hypot(x, z), ridge = Math.sin(x * 0.18 + y * 0.1) * 2.5 + Math.cos(z * 0.18) * 2.5;
                if (d <= rad + ridge) w.setBlockState(new BlockPos(x, y, z), (d > rad + ridge - 1.5) ? EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState() : ((x + y + z) % 17 == 0) ? EywasReachBlocks.GLOWING_ROOT_WOOD.getDefaultState() : Blocks.STONE.getDefaultState(), 2);
            }
        }
        for (int x = -14; x <= 18; x++) for (int z = 44; z <= 68; z++) {
            for (int y = 52; y <= 61; y++) w.setBlockState(new BlockPos(x, y, z), Blocks.STONE.getDefaultState(), 2);
            w.setBlockState(new BlockPos(x, 62, z), EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState(), 2);
            for (int y = 63; y <= 74; y++) w.setBlockState(new BlockPos(x, y, z), Blocks.AIR.getDefaultState(), 2);
        }
        for (int i = 0; i < 480; i++) {
            int gx = rng.nextInt(360) - 180, gz = rng.nextInt(360) - 180;
            if (Math.hypot(gx, gz) < 48 || (Math.abs(gx) < 20 && gz > 40 && gz < 72)) continue;
            BlockPos pos = new BlockPos(gx, findBottomSurfaceY(w, gx, gz), gz);
            if (w.getBlockState(pos).isAir() && !w.getBlockState(pos.down()).getFluidState().isStill())
                growBioluminescentTree(w, pos, 12 + rng.nextInt(13), rng);
        }
        List<int[]> placed = new ArrayList<>();
        for (int a = 0; a < 750 && placed.size() < 52; a++) {
            int rx = 12 + rng.nextInt(16), rz = 12 + rng.nextInt(16), maxR = Math.max(rx, rz);
            int ix = rng.nextInt(460) - 230, iz = rng.nextInt(460) - 230, iy = 125 + rng.nextInt(95);
            if (Math.hypot(ix, iz) < 46 + maxR) continue;
            boolean hit = false;
            for (int[] o : placed) if (Math.hypot(ix - o[0], iz - o[2]) < maxR + o[3] + 12 && Math.abs(iy - o[1]) < 24) hit = true;
            if (!hit) { placed.add(new int[]{ix, iy, iz, maxR}); buildSkyIsland(w, new BlockPos(ix, iy, iz), rx, rz, rng); }
        }
        for (int a = 0; a < placed.size(); a++) for (int b = a + 1; b < placed.size(); b++) {
            int[] p1 = placed.get(a), p2 = placed.get(b);
            double d = Math.hypot(p1[0] - p2[0], p1[2] - p2[2]);
            if (d > 28 && d < 76 && Math.abs(p1[1] - p2[1]) < 16) buildRopeBridge(w, new BlockPos(p1[0], p1[1] + 1, p1[2]), new BlockPos(p2[0], p2[1] + 1, p2[2]));
        }
    }

    public static void growBioluminescentTree(ServerWorld w, BlockPos base, int h, Random rng) {
        BlockState pLeaf = (rng.nextBoolean() ? EywasReachBlocks.SPIRIT_LEAVES_CYAN : EywasReachBlocks.SPIRIT_LEAVES_MAGENTA).getDefaultState();
        BlockState aLeaf = (pLeaf.isOf(EywasReachBlocks.SPIRIT_LEAVES_CYAN) ? EywasReachBlocks.SPIRIT_LEAVES_MAGENTA : EywasReachBlocks.SPIRIT_LEAVES_CYAN).getDefaultState();
        BlockState light = (rng.nextBoolean() ? Blocks.SHROOMLIGHT : Blocks.SEA_LANTERN).getDefaultState();
        for (int y = 0; y < h; y++) {
            w.setBlockState(base.up(y), EywasReachBlocks.GLOWING_ROOT_WOOD.getDefaultState(), 2);
            if (h >= 16) w.setBlockState(base.add(1, y, 0), EywasReachBlocks.MOTHER_TREE_BARK.getDefaultState(), 2);
        }
        w.setBlockState(base.add(1, 0, 1), EywasReachBlocks.BIOLUMINESCENT_MUSHROOM.getDefaultState(), 2);
        w.setBlockState(base.add(-1, 0, -1), light, 2);
        int cr = 4 + rng.nextInt(4); BlockPos top = base.up(h);
        for (int dx = -cr; dx <= cr; dx++) for (int dy = -2; dy <= 3; dy++) for (int dz = -cr; dz <= cr; dz++) {
            if (Math.hypot(dx, dz) + Math.abs(dy) * 0.85 <= cr + 0.4) {
                BlockPos lp = top.add(dx, dy, dz);
                w.setBlockState(lp, ((Math.abs(dx) == 2 && Math.abs(dz) == 2 && dy == -1) || (dx == 0 && dz == 0 && dy == 0)) ? light : ((dx + dy + dz) % 3 == 0) ? aLeaf : pLeaf, 2);
                if (dy == -2 && rng.nextInt(5) == 0) for (int t = 1; t <= 3 + rng.nextInt(5); t++) if (w.getBlockState(lp.down(t)).isAir()) w.setBlockState(lp.down(t), EywasReachBlocks.HANGING_SPIRIT_TENDRIL.getDefaultState(), 2);
            }
        }
    }

    private static void buildSkyIsland(ServerWorld w, BlockPos c, int rx, int rz, Random rng) {
        int maxR = Math.max(rx, rz);
        for (int x = -rx - 2; x <= rx + 2; x++) for (int z = -rz - 2; z <= rz + 2; z++) {
            double norm = Math.hypot(x / (double) rx, z / (double) rz), edge = 1.0 + Math.sin(x * 0.35 + z * 0.25) * 0.14;
            if (norm > edge) continue;
            int depth = (int) ((1.0 - (norm / edge) * (norm / edge)) * (maxR * 1.15) + rng.nextInt(2));
            for (int y = -depth; y <= 0; y++) w.setBlockState(c.add(x, y, z), (y == 0) ? EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState() : (y >= -2) ? Blocks.DIRT.getDefaultState() : ((x + y + z) % 11 == 0) ? EywasReachBlocks.GLOWING_ROOT_WOOD.getDefaultState() : Blocks.STONE.getDefaultState(), 2);
            if (rng.nextInt(12) == 0) w.setBlockState(c.add(x, 1, z), EywasReachBlocks.BIOLUMINESCENT_MUSHROOM.getDefaultState(), 2);
            if (rng.nextInt(14) == 0) for (int t = 1; t <= 5 + rng.nextInt(8); t++) w.setBlockState(c.add(x, -depth - t, z), EywasReachBlocks.HANGING_SPIRIT_TENDRIL.getDefaultState(), 2);
        }
        for (int t = 0; t < 3 + rng.nextInt(3); t++) {
            double ang = (2.0 * Math.PI * t) / 4.0;
            growBioluminescentTree(w, c.add((int) (Math.cos(ang) * (rx * 0.45)), 1, (int) (Math.sin(ang) * (rz * 0.45))), 11 + rng.nextInt(8), rng);
        }
        w.setBlockState(c.add(rx, 0, 0), Blocks.WATER.getDefaultState(), 2);
        w.setBlockState(c.add(-rx, 0, 0), Blocks.WATER.getDefaultState(), 2);
        w.setBlockState(c.add(0, 0, rz), Blocks.WATER.getDefaultState(), 2);
    }

    private static void buildRopeBridge(ServerWorld w, BlockPos a, BlockPos b) {
        int steps = (int) Math.ceil(Math.sqrt(a.getSquaredDistance(b)));
        for (int s = 0; s <= steps; s++) {
            double t = s / (double) steps, sag = Math.sin(t * Math.PI) * 3.5;
            int bx = (int) Math.round(a.getX() + (b.getX() - a.getX()) * t), by = (int) Math.round(a.getY() + (b.getY() - a.getY()) * t - sag), bz = (int) Math.round(a.getZ() + (b.getZ() - a.getZ()) * t);
            for (int off = -1; off <= 1; off++) { w.setBlockState(new BlockPos(bx + off, by, bz), Blocks.SPRUCE_PLANKS.getDefaultState(), 2); w.setBlockState(new BlockPos(bx, by, bz + off), Blocks.SPRUCE_PLANKS.getDefaultState(), 2); }
            if (s % 4 == 0) w.setBlockState(new BlockPos(bx, by + 1, bz), EywasReachBlocks.HANGING_SPIRIT_TENDRIL.getDefaultState(), 2);
        }
    }
}
