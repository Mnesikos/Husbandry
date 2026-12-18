package com.github.mnesikos.husbandry.blockentities;

import com.github.mnesikos.husbandry.Husbandry;
import com.github.mnesikos.husbandry.block.HusbandryBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HusbandryBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRAR = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Husbandry.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimalHomeBlockEntity>> ANIMAL_MANAGER = REGISTRAR.register("animal_manager",
            () -> BlockEntityType.Builder.of(AnimalHomeBlockEntity::new, HusbandryBlocks.BARN_MANAGER.get(), HusbandryBlocks.COOP_MANAGER.get()).build(null));


}