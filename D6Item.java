package com.isaacmod.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.List;

public class D6Item extends Item {
    public D6Item(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(stack, 240);

        if (!world.isClient() && world instanceof ServerWorld serverWorld) {
            Random random = world.getRandom();
            Box box = user.getBoundingBox().expand(6.0);
            List<ItemEntity> nearbyItems = world.getEntitiesByClass(ItemEntity.class, box, e -> !e.cannotPickup());

            if (!nearbyItems.isEmpty()) {
                int registrySize = Registries.ITEM.size();
                for (ItemEntity itemEntity : nearbyItems) {
                    Item rolled = Items.AIR;
                    for (int attempt = 0; attempt < 10; attempt++) {
                        Item candidate = Registries.ITEM.get(random.nextInt(registrySize));
                        if (candidate != Items.AIR && candidate != Items.BEDROCK && candidate != Items.COMMAND_BLOCK) {
                            rolled = candidate;
                            break;
                        }
                    }
                    if (rolled != Items.AIR) {
                        itemEntity.setStack(new ItemStack(rolled, 1));
                        serverWorld.spawnParticles(ParticleTypes.ENCHANT,
                                itemEntity.getX(), itemEntity.getY() + 0.3, itemEntity.getZ(),
                                12, 0.2, 0.2, 0.2, 0.2);
                    }
                }
                user.sendMessage(Text.translatable("message.isaacmod.d6_rerolled", nearbyItems.size()), true);
            } else {
                int roll = random.nextInt(4);
                StatusEffectInstance effect = switch (roll) {
                    case 0 -> new StatusEffectInstance(StatusEffects.SPEED, 200, 1);
                    case 1 -> new StatusEffectInstance(StatusEffects.STRENGTH, 200, 0);
                    case 2 -> new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1);
                    default -> new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 1);
                };
                user.addStatusEffect(effect);
                serverWorld.spawnParticles(ParticleTypes.WITCH,
                        user.getX(), user.getY() + 1.0, user.getZ(),
                        14, 0.4, 0.5, 0.4, 0.1);
                user.sendMessage(Text.translatable("message.isaacmod.d6_buff"), true);
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.9f, 1.3f);

            EquipmentSlot slot = hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.damage(1, user, slot);
        }

        return ActionResult.SUCCESS;
    }
}
