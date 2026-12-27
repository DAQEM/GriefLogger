package com.daqem.grieflogger.event;

import com.daqem.grieflogger.database.service.Services;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.EventsService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class CommandEvent {

    public static void registerEvent() {
        EventsService.Server.COMMAND_PERFORM.register((source, commandString, results, exception) -> {
            performCommand(source, commandString);
            return EventResult.PASS;
        });
    }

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
