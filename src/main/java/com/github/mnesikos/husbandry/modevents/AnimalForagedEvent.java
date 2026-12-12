package com.github.mnesikos.husbandry.modevents;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

import java.util.List;

public class AnimalForagedEvent extends Event implements ICancellableEvent {
    private final Player player;
    private final Entity animal;
    private final int affection;
    private final List<ItemStack> items;

    public AnimalForagedEvent(Player player, Entity animal, int affection, List<ItemStack> items) {
        this.player = player;
        this.animal = animal;
        this.affection = affection;
        this.items = items;
    }

    public Player getPlayer() {
        return player;
    }

    public int getAffection() {
        return affection;
    }

    public Entity getAnimal() {
        return animal;
    }

    public List<ItemStack> getItems() {
        return items;
    }
}