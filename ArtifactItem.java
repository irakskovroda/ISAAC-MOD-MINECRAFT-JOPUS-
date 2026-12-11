package com.isaacmod.item;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ArtifactItem extends Item {
    private final RegistryEntry<StatusEffect> effect;
    private final int duration;
    private final int amplifier;
    private final boolean fullHeal;

    public ArtifactItem(Settings settings, RegistryEntry<StatusEffect> effect, int duration, int amplifier, boolean fullHeal) {
        super(settings);
        this.effect = effect;
        this.duration = duration;
        this.amplifier = amplifier;
        this.fullHeal = fullHeal;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(stack, 160);
        if (!world.isClient()) {
            user.addStatusEffect(new StatusEffectInstance(effect, duration, amplifier));
            if (fullHeal) {
                user.heal(user.getMaxHealth());
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.25f);
        }
        return ActionResult.SUCCESS;
    }
}
