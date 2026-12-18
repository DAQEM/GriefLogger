package com.daqem.grieflogger.event;

import com.daqem.grieflogger.database.service.Services;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class CommandEvent {

    public static void performCommand(CommandSourceStack source, String command) {
        ServerPlayer player = source.getPlayer();
        if (player != null) {
            Services.COMMAND.insert(
                    player.getUUID(),
                    player.level(),
                    player.getOnPos(),
                    command
            );
        }
    }
}
