package com.github.mnesikos.husbandry.block;

import com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity;
import com.github.mnesikos.husbandry.blockentities.HusbandryBlockEntities;
import com.github.mnesikos.husbandry.gui.AnimalHomeMenu;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;


public class AnimalHomeBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty DELUXE = BooleanProperty.create("deluxe");

    public AnimalHomeBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DELUXE, false));
    }

    @Nullable
    protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(BlockEntityType<A> serverType, BlockEntityType<E> clientType, BlockEntityTicker<? super E> ticker) {
        return (BlockEntityTicker<A>) ticker;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite()).setValue(DELUXE, false);
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, DELUXE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new AnimalHomeBlockEntity(pPos, pState);
    }


    @Override
    public InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
        if (!pLevel.isClientSide) {
            if (pLevel.getBlockEntity(pPos) instanceof AnimalHomeBlockEntity animalHomeBlockEntity) {
                List<Entity> animals = animalHomeBlockEntity.getAssignedAnimalsAsEntities((ServerLevel) pLevel, true);
                pPlayer.openMenu(new SimpleMenuProvider(
                        (cId, inv, playerEntity) -> new AnimalHomeMenu(cId, inv, animalHomeBlockEntity),
                        Component.translatable("container.husbandry.animal_home")
                ), buffer -> {
                    buffer.writeBlockPos(pPos);
                    ByteBufCodecs.VAR_INT.encode(buffer, animals.size());
                    for (Entity entity : animals) {
                        ByteBufCodecs.VAR_INT.encode(buffer, entity.getId());
                    }
                });
            } else {
                throw new IllegalStateException("No Container Provider for Cafe Manager!");
            }
        }
        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        int radius = 8;
        // TODO: Communicate to player somehow
        for (BlockPos scanPos : BlockPos.betweenClosed(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
            if (level.getBlockState(scanPos).is(this)) {
                return false;
            }
        }
        return super.canSurvive(state, level, pos);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        return createTickerHelper(pBlockEntityType, HusbandryBlockEntities.ANIMAL_MANAGER.get(),
                (pLevel1, pPos, pState1, pBlockEntity) -> pBlockEntity.tick(pLevel1, pPos, pState1));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }
}