package com.isaacmod.item;

import com.isaacmod.entity.IsaacBombEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class IsaacBombItem extends Item {
    public IsaacBombItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(stack, 25);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.PLAYERS, 0.8f, 1.1f);
        if (!world.isClient()) {
            IsaacBombEntity bomb = new IsaacBombEntity(world, user);
            bomb.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, 1.1f, 1.5f);
            world.spawnEntity(bomb);
        }
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }
}
