package com.daqem.grieflogger.model;

import com.daqem.grieflogger.GriefLogger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

public class SimpleItemStack {

    private final Item item;
    private int count;
    private final @Nullable CompoundTag tag;

    public SimpleItemStack(ItemStack itemStack) {
        // The stack can still change while this one waits in the queue, and an empty tag is the same as no tag.
        this(itemStack.getItem(), itemStack.getCount(), itemStack.hasTag() ? itemStack.getTag().copy() : null);
    }

    public SimpleItemStack(ResourceLocation itemLocation, int count, @Nullable CompoundTag tag) {
        this.item = BuiltInRegistries.ITEM.get(itemLocation);
        this.count = count;
        this.tag = tag;
    }

    public SimpleItemStack(Item item, int count, @Nullable CompoundTag tag) {
        this.item = item;
        this.count = count;
        this.tag = tag;
    }

    @Override
    public boolean equals(Object o) {
        //DOES NOT CHECK COUNT
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SimpleItemStack that = (SimpleItemStack) o;
        return Objects.equals(item, that.item) && Objects.equals(tag, that.tag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(item, count, tag);
    }

    public Item getItem() {
        return item;
    }

    public int getCount() {
        return count;
    }

    public @Nullable CompoundTag getTag() {
        return tag;
    }

    public boolean hasTag() {
        return tag != null;
    }

    public boolean hasNoTag() {
        return tag == null;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void addCount(int count) {
        this.count += count;
    }

    public byte @Nullable [] getTagBytes() {
        if (tag == null) {
            return null;
        }
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            NbtIo.writeCompressed(tag, outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            GriefLogger.LOGGER.error("Failed to serialize item tag", e);
            return null;
        }
    }

    public ItemStack toItemStack() {
        ItemStack itemStack = new ItemStack(item, count);
        if (tag != null) {
            itemStack.setTag(tag.copy());
        }
        return itemStack;
    }

    public boolean isEmpty() {
        return item.equals(ItemStack.EMPTY.getItem()) || count == 0;
    }
}