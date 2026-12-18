package com.daqem.grieflogger.event;

import com.daqem.grieflogger.database.service.Services;
import com.daqem.grieflogger.model.action.SessionAction;
import com.daqem.knot.events.EventsService;
import com.mojang.authlib.GameProfile;

import java.util.UUID;

public class PlayerJoinEvent {

    public static void registerEvent() {
        EventsService.Player.PLAYER_JOIN.register(player -> {
            GameProfile gameProfile = player.getGameProfile();
            UUID uuid = gameProfile.getId();

            Services.USER.insertOrUpdateName(
                    uuid,
                    gameProfile.getName()
            );

            Services.SESSION.insert(
                    uuid,
                    player.level(),
                    player.getOnPos(),
                    SessionAction.JOIN
            );
        });
    }
}
