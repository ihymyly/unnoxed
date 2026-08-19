/*
 * -------------------------------------------------------------------
 * Nox
 * Copyright (c) 2026 SciRave
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * -------------------------------------------------------------------
 */

package net.scirave.nox.polymer.blocks;

import eu.pb4.polymer.core.api.block.PolymerBlock;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.scirave.nox.Nox;
import org.jetbrains.annotations.Nullable;

public class NoxCobwebBlock extends BlockWithEntity implements PolymerBlock {

    public NoxCobwebBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new NoxCobwebBlockEntity(pos, state);
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state) {
        return Blocks.COBWEB.getDefaultState();
    }

    @Override
    public Block getPolymerBlock(BlockState state) {
        return Blocks.COBWEB;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient
        ? null : checkType(type,Nox.NOX_COBWEB_BLOCK_ENTITY,(w, p, s, be) -> NoxCobwebBlockEntity.tick(w, p, be));
    }
}