package io.github.heidi.eywasreach;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class NaviAvatarManager {
    private static final String[] TRIBE_NAMES = {
        "§3Teal & Dark Teal Striped Na'vi",
        "§9Blue & Dark Blue Striped Na'vi",
        "§cGrey & Red Striped Na'vi"
    };

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("navicolor").executes(ctx -> {
                ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                int next = 1;
                for (String tag : p.getCommandTags()) {
                    if (tag.equals("navi_0")) next = 1;
                    else if (tag.equals("navi_1")) next = 2;
                    else if (tag.equals("navi_2")) next = 0;
                }
                p.removeCommandTag("navi_0");
                p.removeCommandTag("navi_1");
                p.removeCommandTag("navi_2");
                p.addCommandTag("navi_" + next);
                p.sendMessage(Text.literal("§bAvatar Form: " + TRIBE_NAMES[next]), true);
                return 1;
            }))
        );
    }
}
