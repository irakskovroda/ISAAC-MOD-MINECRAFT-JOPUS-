package com.isaacmod.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class RedHeartItem extends Item {
    private final float healAmount;
    private final boolean giveAbsorption;
    private final boolean golden;

    public RedHeartItem(Settings settings, float healAmount, boolean giveAbsorption, boolean golden) {
        super(settings);
        this.healAmount = healAmount;
        this.giveAbsorption = giveAbsorption;
        this.golden = golden;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!giveAbsorption && user.getHealth() >= user.getMaxHealth()) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            if (healAmount > 0) user.heal(healAmount);
            if (giveAbsorption) {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200, golden ? 2 : 1));
                if (golden) {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 600, 0));
                }
            }
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.HEART, user.getX(), user.getY() + 1.2, user.getZ(),
                        6, 0.3, 0.3, 0.3, 0.05);
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8f, 1.2f);
            stack.decrementUnlessCreative(1, user);
        }
        return ActionResult.SUCCESS;
    }
}
