package com.github.mnesikos.husbandry.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

import static com.github.mnesikos.husbandry.Husbandry.loc;

public class HusbandryTags {
    public static class EntityTypes {
        public static final TagKey<EntityType<?>> PET_ANIMAL = TagKey.create(Registries.ENTITY_TYPE, loc("pet_animal"));
        public static final TagKey<EntityType<?>> HUSBANDRY_ANIMAL = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal"));

        public static final TagKey<EntityType<?>> BARN_ANIMAL = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/barn_animal"));
        public static final TagKey<EntityType<?>> COOP_ANIMAL = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/coop_animal"));

        public static final TagKey<EntityType<?>> MILKABLE = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/milkable"));
        public static final TagKey<EntityType<?>> BIRD = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/bird"));
        public static final TagKey<EntityType<?>> TIER_TWO = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/tier_two"));
        public static final TagKey<EntityType<?>> TIER_THREE = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/tier_three"));
        public static final TagKey<EntityType<?>> INFERTILE = TagKey.create(Registries.ENTITY_TYPE, loc("infertile"));
        public static final TagKey<EntityType<?>> COLD = TagKey.create(Registries.ENTITY_TYPE, loc("husbandry_animal/cold"));
    }

    public static class Blocks {
        public static final TagKey<Block> COLD = TagKey.create(Registries.BLOCK, loc("cold"));
    }
}
