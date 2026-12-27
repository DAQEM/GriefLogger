package com.daqem.grieflogger.event.item;

import com.daqem.grieflogger.event.block.BreakBlockEvent;
import com.daqem.grieflogger.event.block.PlaceBlockEvent;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.EventsService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class ItemEvents {

    public static void registerEvents() {
        EventsService.Item.CRAFT_ITEM.register(CraftItemEvent::onCraftItem);
        EventsService.Item.PICKUP_ITEM.register(PickupItemEvent::onPickupItem);
        EventsService.Player.SMELT_ITEM.register(SmeltItemEvent::onSmeltItem);

        EventsService.Item.ITEM_BREAK.register((player, brokenItem) ->
                BreakItemEvent.breakItem(player, brokenItem.copyWithCount(1)));

        EventsService.Item.EMPTY_BUCKET_POST.register((user, level, pos, placedState) -> {
            if (user instanceof ServerPlayer serverPlayer) {
                PlaceBlockEvent.placeBlock(level, pos, placedState, serverPlayer);
            }
        });

        EventsService.Item.FILL_BUCKET.register((player, filledBucket, level, pos, fluidState) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                BreakBlockEvent.breakBlock(level, pos, fluidState, serverPlayer);
            }
        });

        EventsService.Item.FINISH_USING.register((entity, level, itemStack) -> {
            if (entity instanceof Player player) {
                ConsumeItemEvent.consumeItem(player, itemStack.copyWithCount(1));
            }
        });

        EventsService.Item.THROW_ITEM.register((player, projectile) ->
                ThrowItemEvent.throwItem(player, projectile.getItem()));

        EventsService.Player.SHOOT_PROJECTILE.register((player, arrow) ->
                ShootItemEvent.shootItem(player, arrow.knot$getPickupItem()));

        EventsService.Item.DROP_ITEM.register((player, itemEntity) -> {
            DropItemEvent.onDropItem(player, itemEntity);
            return EventResult.PASS;
        });

        EventsService.Item.PLAYER_DEATH_DROP.register(DropItemEvent::onDropItem);
    }
}
