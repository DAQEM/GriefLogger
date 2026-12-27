package com.daqem.grieflogger.event.item;

import com.daqem.grieflogger.player.GriefLoggerServerPlayer;
import com.daqem.knot.events.EventResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import com.daqem.knot.api.world.entity.IAbstractArrow;
import com.daqem.knot.events.EventsService;

public class ItemEvents {

    public static void registerEvents() {
        EventsService.Player.OPEN_MENU.register((player, provider) -> {
            if (player instanceof GriefLoggerServerPlayer data) data.grieflogger$openMenu(provider);
        });
        EventsService.Player.CLOSE_CONTAINER.register(player -> {
            if (player instanceof GriefLoggerServerPlayer data) data.grieflogger$doCloseContainer();
        });
        EventsService.Server.Tick.SERVER_PLAYER_PRE.register(player -> {
            if (player instanceof GriefLoggerServerPlayer data) data.grieflogger$tick();
        });
        EventsService.Player.DROP_POST.register(DropItemEvent::onDropItem);
        EventsService.Item.ITEM_BREAK.register((player, stack) -> BreakItemEvent.breakItem(player, stack.copyWithCount(1)));
        EventsService.Player.EAT.register((player, stack) -> {
            ConsumeItemEvent.consumeItem(player, stack.copyWithCount(1));
            return EventResult.PASS;
        });
        EventsService.Player.DRINK.register((player, stack) -> {
            ConsumeItemEvent.consumeItem(player, stack.copyWithCount(1));
            return EventResult.PASS;
        });
        EventsService.Entity.PROJECTILE_SHOOT.register((projectile, shooter, xRot, yRot, offset, speed, inaccuracy) -> {
            if (shooter instanceof Player player) {
                if (projectile instanceof ThrowableItemProjectile thrown) {
                    ThrowItemEvent.throwItem(player, thrown.getItem());
                } else if (projectile instanceof IAbstractArrow arrow) {
                    ShootItemEvent.shootItem(player, arrow.knot$getPickupItem());
                }
            }
        });
        EventsService.Item.CRAFT_ITEM.register(CraftItemEvent::onCraftItem);
        EventsService.Item.PICKUP_ITEM.register(PickupItemEvent::onPickupItem);
        EventsService.Player.SMELT_ITEM.register(SmeltItemEvent::onSmeltItem);
    }
}
