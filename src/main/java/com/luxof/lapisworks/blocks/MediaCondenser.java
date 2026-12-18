package com.luxof.lapisworks.blocks;

import at.petrak.hexcasting.api.utils.NBTHelper;
import at.petrak.hexcasting.common.lib.HexBlocks;
import com.luxof.lapisworks.blocks.entities.MediaCondenserEntity;
import com.luxof.lapisworks.init.ModItems;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MediaCondenser extends BlockWithEntity {
    public MediaCondenser() {
        super(Settings.copy(HexBlocks.SLATE_BLOCK));
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos arg0, BlockState arg1) {
        return new MediaCondenserEntity(arg0, arg1);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    // fffffFFFUCK your explosion drop chances!
    @SuppressWarnings("deprecation")
    @Override
    public void onStateReplaced(
        BlockState state,
        World world,
        BlockPos pos,
        BlockState newState,
        boolean moved
    ) {
        if (state.isOf(newState.getBlock())) {
            super.onStateReplaced(state, world, pos, newState, moved);
            return;
        }
        MediaCondenserEntity condenser = (MediaCondenserEntity)world.getBlockEntity(pos);
        ItemStack stack = new ItemStack(ModItems.MEDIA_CONDENSER);
        NBTHelper.putLong(stack, "media", condenser.media);
        NBTHelper.putLong(stack, "max", condenser.mediaCap);

        ItemScatterer.spawn(
            world,
            pos,
            DefaultedList.copyOf(ItemStack.EMPTY, stack)
        );
        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Override
    public void onPlaced(
        World world,
        BlockPos pos,
        BlockState state,
        @Nullable LivingEntity placer,
        ItemStack itemStack
    ) {
        MediaCondenserEntity condenser = (MediaCondenserEntity)world.getBlockEntity(pos);
        condenser.media = NBTHelper.getLong(itemStack, "media", 0L);
        condenser.mediaCap = NBTHelper.getLong(itemStack, "max", 640000L);
        condenser.save();
    }
}
