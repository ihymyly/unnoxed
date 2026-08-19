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

package net.scirave.nox.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HostileEntity.class)
public abstract class HostileEntityMixin extends MobEntityMixin {

@Shadow public abstract ItemStack getProjectileType(ItemStack stack);

@Inject(method = "canSpawnInDark", at = @At("HEAD"), cancellable = true)
private static void nox$caveSpiderOnlyInCaves(
        EntityType<? extends HostileEntity> type,
        ServerWorldAccess world,
        SpawnReason spawnReason,
        BlockPos pos,
        net.minecraft.util.math.random.Random random,
        CallbackInfoReturnable<Boolean> cir
) {
    if (type != EntityType.CAVE_SPIDER || spawnReason != SpawnReason.NATURAL) {
        return;
    }


    if (world.isSkyVisibleAllowingSea(pos)) {
        cir.setReturnValue(false);
        return;
    }

    int surfaceY = world.getTopY(
            Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
            pos.getX(),
            pos.getZ()
    );

    if (pos.getY() >= surfaceY) {
        cir.setReturnValue(false);
        }
    }
}