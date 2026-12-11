package com.github.mnesikos.husbandry.modevents;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class AnimalMilkedEvent extends Event implements ICancellableEvent {
    private final Player player;
    private final Entity animal;
    private final int affection;
    private final ItemStack item;

    public AnimalMilkedEvent(Player player, Entity animal, int affection, ItemStack item) {
        this.player = player;
        this.animal = animal;
        this.affection = affection;
        this.item = item;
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

    public ItemStack getItem() {
        return item;
    }
}