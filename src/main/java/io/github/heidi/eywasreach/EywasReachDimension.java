package io.github.heidi.eywasreach;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.registry.*;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.Set;

public class EywasReachDimension {
    public static final RegistryKey<World> PANDORA_KEY = RegistryKey.of(
        RegistryKeys.WORLD, Identifier.of(EywasReachBlocks.MOD_ID, "pandora"));

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) ->
            dispatcher.register(CommandManager.literal("eywasreach").executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                ServerWorld target = player.getServer().getWorld(PANDORA_KEY);
                if (target == null) {
                    ctx.getSource().sendError(Text.literal("Pandora dimension not loaded!"));
                    return 0;
                }
                if (player.getWorld().getRegistryKey() == PANDORA_KEY) {
                    ServerWorld overworld = player.getServer().getOverworld();
                    BlockPos spawn = overworld.getSpawnPos();
                    player.teleport(overworld, spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5, Set.of(), player.getYaw(), player.getPitch());
                } else {
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            target.setBlockState(new BlockPos(dx, 119, dz), EywasReachBlocks.PANDORA_MOSS_BLOCK.getDefaultState());
                        }
                    }
                    MotherTreeBuilder.buildMotherTree(target);
                    PandoraWorldPopulator.populateValleyAndSky(target);
                    IkranMountManager.spawnIkranFlock(target, new BlockPos(0, 64, 52));
                    int sy = PandoraWorldPopulator.findBottomSurfaceY(target, 0, 56);
                    player.teleport(target, 0.5, sy + 0.5, 56.5, Set.of(), 180.0f, -25.0f);
                }
                return 1;
            }))
        );
    }
}
