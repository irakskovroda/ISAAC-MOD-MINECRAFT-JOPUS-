package com.isaacmod.entity;

import com.isaacmod.IsaacMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

public class TearEntity extends ThrownItemEntity {
    private float tearDamage = 4.5f;
    private boolean homing = false;
    private boolean poisonous = false;
    private boolean big = false;

    public TearEntity(EntityType<? extends TearEntity> entityType, World world) {
        super(entityType, world);
    }

    public TearEntity(World world, LivingEntity owner) {
        super(IsaacMod.TEAR_ENTITY, owner, world, new ItemStack(IsaacMod.TEAR_ITEM));
    }

    public void setTearDamage(float tearDamage) { this.tearDamage = tearDamage; }
    public void setHoming(boolean homing) { this.homing = homing; }
    public void setPoisonous(boolean poisonous) { this.poisonous = poisonous; }
    public void setBig(boolean big) { this.big = big; }

    @Override
    protected Item getDefaultItem() {
        return IsaacMod.TEAR_ITEM;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getEntityWorld().isClient()) {
            if (homing) {
                this.getEntityWorld().addParticleClient(ParticleTypes.WITCH,
                        this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            } else if (big) {
                this.getEntityWorld().addParticleClient(ParticleTypes.SPLASH,
                        this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
            return;
        }

        if (homing && this.age > 2) {
            Box search = this.getBoundingBox().expand(8.5);
            List<LivingEntity> candidates = this.getEntityWorld().getEntitiesByClass(
                    LivingEntity.class, search,
                    e -> e != this.getOwner() && e.isAlive()
                            && !(e instanceof VillagerEntity) && !(e instanceof WanderingTraderEntity)
                            && (e instanceof HostileEntity || (this.getOwner() instanceof IsaacEntity isaac && e == isaac.getTarget()))
            );
            candidates.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(this)));
            if (!candidates.isEmpty()) {
                LivingEntity target = candidates.get(0);
                Vec3d desired = new Vec3d(target.getX(), target.getBodyY(0.5), target.getZ())
                        .subtract(new Vec3d(this.getX(), this.getY(), this.getZ()))
                        .normalize().multiply(0.95);
                Vec3d current = this.getVelocity();
                this.setVelocity(current.lerp(desired, 0.35));
            }
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();
        if (!this.getEntityWorld().isClient() && this.getEntityWorld() instanceof ServerWorld serverWorld) {
            if (target != this.getOwner()) {
                target.damage(serverWorld, this.getDamageSources().thrown(this, this.getOwner()), tearDamage);
                if (poisonous && target instanceof LivingEntity living) {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1));
                }
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getEntityWorld().isClient()) {
            if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(homing ? ParticleTypes.WITCH : ParticleTypes.SPLASH,
                        this.getX(), this.getY(), this.getZ(),
                        big ? 16 : 8, 0.2, 0.2, 0.2, 0.1);
            }
            this.playSound(SoundEvents.ENTITY_GENERIC_SPLASH, 0.6f, big ? 0.8f : 1.4f);
            this.discard();
        }
    }
}
