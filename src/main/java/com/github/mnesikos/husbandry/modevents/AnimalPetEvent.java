package com.github.mnesikos.husbandry.modevents;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class AnimalPetEvent extends Event implements ICancellableEvent {
    private final Player player;
    private final Entity animal;
    private final int affection;

    public AnimalPetEvent(Player player, Entity animal, int affection) {
        this.player = player;
        this.animal = animal;
        this.affection = affection;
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
}