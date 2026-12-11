package com.isaacmod.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class BibleItem extends Item {
    public BibleItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(stack, 200);
        if (!world.isClient()) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 50, 1));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 160, 0));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1));
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.8f, 1.5f);
        }
        return ActionResult.SUCCESS;
    }
}
