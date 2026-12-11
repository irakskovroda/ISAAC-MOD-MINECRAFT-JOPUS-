package com.isaacmod.entity;

import com.isaacmod.IsaacMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class IsaacBombEntity extends ThrownItemEntity {
    public IsaacBombEntity(EntityType<? extends IsaacBombEntity> entityType, World world) {
        super(entityType, world);
    }

    public IsaacBombEntity(World world, LivingEntity owner) {
        super(IsaacMod.BOMB_ENTITY, owner, world, new ItemStack(IsaacMod.ISAAC_BOMB_ITEM));
    }

    @Override
    protected Item getDefaultItem() {
        return IsaacMod.ISAAC_BOMB_ITEM;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) {
            this.getEntityWorld().addParticleClient(ParticleTypes.SMOKE,
                    this.getX(), this.getY() + 0.2, this.getZ(), 0, 0.05, 0);
        }
        if (this.age >= 35 && !this.getEntityWorld().isClient()) {
            explode();
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getEntityWorld().isClient()) {
            explode();
        }
    }

    private void explode() {
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.createExplosion(this, this.getX(), this.getY(), this.getZ(), 2.6f, World.ExplosionSourceType.MOB);
            this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.0f, 1.0f);
        }
        this.discard();
    }
}
