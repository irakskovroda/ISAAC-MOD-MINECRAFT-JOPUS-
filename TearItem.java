package com.isaacmod.item;

import com.isaacmod.entity.TearEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class TearItem extends Item {
    public TearItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.PLAYERS,
                0.7f, 1.1f / (world.getRandom().nextFloat() * 0.4f + 0.8f));

        if (!world.isClient()) {
            TearEntity tear = new TearEntity(world, user);
            tear.setItem(stack);
            tear.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, 1.45f, 1.5f);
            world.spawnEntity(tear);
        }

        user.incrementStat(Stats.USED.getOrCreateStat(this));
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }
}
