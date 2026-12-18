package com.daqem.grieflogger.model.history;

import java.util.UUID;

import com.daqem.grieflogger.GriefLogger;
import com.daqem.grieflogger.i18n.LanguageManager;
import com.daqem.grieflogger.model.BlockPosition;
import com.daqem.grieflogger.model.SimpleItemStack;
import com.daqem.grieflogger.model.Time;
import com.daqem.grieflogger.model.User;
import com.daqem.grieflogger.model.action.IAction;
import com.daqem.grieflogger.model.action.ItemAction;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class ItemHistory extends History {

    protected final SimpleItemStack itemStack;
    private final String material;

    public ItemHistory(long time, String name, String uuid, int x, int y, int z, String material, @Nullable CompoundTag data, int amount, int action) {
        super(new Time(time), new User(name, UUID.fromString(uuid)), new BlockPosition(x, y, z), ItemAction.fromId(action));
        this.itemStack = new SimpleItemStack(new ResourceLocation(material), amount, data);
        this.material = material;
    }

    public ItemHistory(Time time, User user, BlockPosition position, SimpleItemStack itemStack, IAction action) {
        super(time, user, position, action);
        this.itemStack = itemStack;
        this.material = BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString();
    }

    public SimpleItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public Component getComponent() {
        return getTime().getFormattedTimeAgo().append(" ")
                .append(getAction().getPrefix()).append(" ")
                .append(getUser().getNameComponent()).append(" ")
                .append(getAction().getPastTense()).append(" ")
                .append(Component.literal(String.valueOf(getItemStack().getCount()))).append(" ")
                .append(getMaterialComponent());
    }

    @Override
    public Component getMaterialComponent() {
        // The item does not exist anymore, for example because its mod was removed. An empty stack cannot be sent to the player.
        if (this.itemStack.isEmpty()) {
            MutableComponent unknownComponent = GriefLogger.themedLiteral(this.material.replace("minecraft:", ""));
            return unknownComponent
                    .withStyle(unknownComponent
                            .getStyle()
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(this.material))));
        }

        MutableComponent mutableComponent = GriefLogger.themedLiteral(LanguageManager.getString(this.itemStack.getItem().getDescriptionId()));
        return mutableComponent
                .withStyle(mutableComponent
                        .getStyle()
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(this.itemStack.toItemStack().copyWithCount(1)))));

    }
}
