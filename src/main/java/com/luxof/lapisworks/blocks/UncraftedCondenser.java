package com.luxof.lapisworks.blocks;

import at.petrak.hexcasting.common.lib.HexBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;

public class UncraftedCondenser extends Block {
    public UncraftedCondenser() {
        super(Settings.copy(HexBlocks.SLATE_BLOCK));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
}
