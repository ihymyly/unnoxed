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

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.BlazeEntity;
import net.scirave.nox.config.NoxConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlazeEntity.ShootFireballGoal.class)
public abstract class BlazeShootFireballGoalMixin{

    @Shadow
    private int fireballCooldown;

    @Shadow
    @Final
    private BlazeEntity blaze;
    @Shadow
    private int fireballsFired;
    @Unique
    private int windup = -1;
    @Unique
    private boolean movingLeft = false;
    @Unique
    private boolean heldShield = false;

    private double getFollowRange() {
        return this.blaze.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
    }

    boolean extraTick = false;
    @Inject(method = "tick", at = @At("HEAD"))
    public void nox$blazeLessFireballCooldown(CallbackInfo ci) {
        if(NoxConfig.lessBlazeFireballCooldown) {
            if (extraTick) {
                this.fireballCooldown--;
                extraTick = false;
            } else {
                extraTick = true;
            }
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/mob/BlazeEntity;getX()D", ordinal = 0), cancellable = true)
    public void nox$blazeDontShootShields(CallbackInfo ci) {
        if (this.fireballsFired != 1) return;

        LivingEntity target = this.blaze.getTarget();
        if (target == null) return;

        DamageSource fakeSource = this.blaze.getWorld().getDamageSources().mobProjectile(this.blaze, this.blaze);

        if (windup > 0) {
            windup--;
            ci.cancel();
            return;
        }

        if (target.isBlocking() && target.blockedByShield(fakeSource)) {
            heldShield = true;
            ci.cancel();
            return;
        }

        if (heldShield) {
            heldShield = false;
            windup = 6;
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At(value = "TAIL"))
    public void nox$blazeStrafe(CallbackInfo ci) {
        LivingEntity target = this.blaze.getTarget();
        if (target != null) {

            this.blaze.lookAtEntity(target, 30.0F, 30.0F);
            boolean backward = false;

            double d = this.blaze.squaredDistanceTo(target.getX(), target.getY(), target.getZ());
            if (d < this.getFollowRange() * 0.75) {
                backward = true;
            }

            if ((double) this.blaze.getRandom().nextFloat() < 0.1F) {
                this.movingLeft = !this.movingLeft;
            }

            this.blaze.getMoveControl().strafeTo(backward ? -0.5F : 0.5F, this.movingLeft ? 0.5F : -0.5F);
        }
    }
}