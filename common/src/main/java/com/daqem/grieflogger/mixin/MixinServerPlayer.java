package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.GriefLogger;
import com.daqem.grieflogger.block.container.ContainerHandler;
import com.daqem.grieflogger.block.container.ContainerTransactionManager;
import com.daqem.grieflogger.block.container.ContainersTransactionManager;
import com.daqem.grieflogger.block.container.IContainerTransactionManager;
import com.daqem.grieflogger.command.page.Page;
import com.daqem.grieflogger.database.service.Services;
import com.daqem.grieflogger.model.SimpleItemStack;
import com.daqem.grieflogger.model.action.ItemAction;
import com.daqem.grieflogger.model.history.IHistory;
import com.daqem.grieflogger.player.GriefLoggerServerPlayer;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.*;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player implements GriefLoggerServerPlayer {

    @Unique
    private boolean grieflogger$inspecting = false;
    @Unique
    private IContainerTransactionManager grieflogger$containerTransactionManager;
    @Unique
    private final Map<ItemAction, List<SimpleItemStack>> grieflogger$itemQueue = new HashMap<>();
    @Unique
    private final List<Page> grieflogger$pages = new ArrayList<>();

    public MixinServerPlayer(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @Unique
    public boolean grieflogger$isInspecting() {
        return grieflogger$inspecting;
    }

    @Unique
    public void grieflogger$setInspecting(boolean inspecting) {
        this.grieflogger$inspecting = inspecting;
    }

    @Unique
    public void grieflogger$sendInspectMessage(List<IHistory> historyList) {
        if (historyList.isEmpty()) {
            if (((Player) this) instanceof ServerPlayer serverPlayer)
                serverPlayer.sendSystemMessage(GriefLogger.translate("lookup.no_history", GriefLogger.getName()));
        } else {
            List<Page> pages = Page.convertToPages(historyList, true);
            grieflogger$setPages(pages);
            Page pageToDisplay = pages.getFirst();
            pageToDisplay.sendToPlayer(grieflogger$asServerPlayer());
        }
    }

    @Unique
    public ServerPlayer grieflogger$asServerPlayer() {
        return (ServerPlayer) (Object) this;
    }

    @Override
    public List<Page> grieflogger$getPages() {
        return grieflogger$pages;
    }

    @Override
    public void grieflogger$setPages(List<Page> pages) {
        grieflogger$pages.clear();
        grieflogger$pages.addAll(pages);
    }

    @Override
    public void grieflogger$onOpenMenu(MenuProvider provider) {
        Optional<BaseContainerBlockEntity> container = ContainerHandler.getContainer(provider);
        if (container.isPresent()) {
            this.grieflogger$containerTransactionManager = new ContainerTransactionManager(container.get());
        } else {
            ContainerHandler.getContainers(provider).ifPresent(containers -> {
                this.grieflogger$containerTransactionManager = new ContainersTransactionManager(containers);
            });
        }
    }

    @Override
    public void grieflogger$onCloseContainer() {
        IContainerTransactionManager transactionManager = this.grieflogger$containerTransactionManager;
        if (transactionManager != null) {
            this.grieflogger$containerTransactionManager = null;
            transactionManager.finalize(grieflogger$asServerPlayer());
        }
    }

    @Override
    public void grieflogger$flushItemQueue() {
        if (!grieflogger$itemQueue.isEmpty()) {
            Map<ItemAction, List<SimpleItemStack>> queuedItems = new HashMap<>(grieflogger$itemQueue);
            grieflogger$itemQueue.clear();
            Services.ITEM.insertMap(getUUID(), level(), blockPosition(), queuedItems);
        }
    }

    public void griefLogger$addItemToQueue(ItemAction action, SimpleItemStack itemStack) {
        List<SimpleItemStack> itemStacks = grieflogger$itemQueue.get(action);
        if (itemStacks != null) {
            SimpleItemStack existingItemStack = itemStacks.stream().filter(itemStack::equals).findFirst().orElse(null);
            if (existingItemStack != null) {
                existingItemStack.setCount(existingItemStack.getCount() + itemStack.getCount());
                return;
            }
        }
        grieflogger$itemQueue.computeIfAbsent(action, k -> new ArrayList<>()).add(itemStack);
    }
}
