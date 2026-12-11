package com.isaacmod.entity;

import com.isaacmod.IsaacMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TrackOwnerAttackerGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IsaacEntity extends TameableEntity implements RangedAttackMob {
    private static final TrackedData<Boolean> BRIMSTONE =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SACRED_HEART =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SPOON_BENDER =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> POLYPHEMUS =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SAD_ONION =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> CRICKETS_HEAD =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SCORPIO =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> HOLY_MANTLE =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> GROWTH_HORMONES =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private int cryParticleTick = 0;
    private int attackCooldown = 0;

    public IsaacEntity(EntityType<? extends TameableEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createIsaacAttributes() {
        return TameableEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 24.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.FOLLOW_RANGE, 24.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 4.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(BRIMSTONE, false);
        builder.add(SACRED_HEART, false);
        builder.add(SPOON_BENDER, false);
        builder.add(POLYPHEMUS, false);
        builder.add(SAD_ONION, false);
        builder.add(CRICKETS_HEAD, false);
        builder.add(SCORPIO, false);
        builder.add(HOLY_MANTLE, false);
        builder.add(GROWTH_HORMONES, false);
    }

    public boolean hasBrimstone() { return this.dataTracker.get(BRIMSTONE); }
    public boolean hasSacredHeart() { return this.dataTracker.get(SACRED_HEART); }
    public boolean hasSpoonBender() { return this.dataTracker.get(SPOON_BENDER); }
    public boolean hasPolyphemus() { return this.dataTracker.get(POLYPHEMUS); }
    public boolean hasSadOnion() { return this.dataTracker.get(SAD_ONION); }
    public boolean hasCricketsHead() { return this.dataTracker.get(CRICKETS_HEAD); }
    public boolean hasScorpio() { return this.dataTracker.get(SCORPIO); }
    public boolean hasHolyMantle() { return this.dataTracker.get(HOLY_MANTLE); }
    public boolean hasGrowthHormones() { return this.dataTracker.get(GROWTH_HORMONES); }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new SitGoal(this));
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.05, 16, 16.0f));
        this.goalSelector.add(3, new FollowOwnerGoal(this, 1.15, 6.0f, 2.5f));
        this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));

        this.targetSelector.add(1, new TrackOwnerAttackerGoal(this));
        this.targetSelector.add(2, new AttackWithOwnerGoal(this));
        this.targetSelector.add(3, new RevengeGoal(this));
        this.targetSelector.add(4, new ActiveTargetGoal<>(this, HostileEntity.class, true));
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        if (target instanceof VillagerEntity || target instanceof WanderingTraderEntity || target instanceof IronGolemEntity) {
            return false;
        }
        if (this.isTamed() && this.getOwner() == target) {
            return false;
        }
        if (this.isTamed() && target instanceof TameableEntity other && other.isTamed() && other.getOwner() == this.getOwner()) {
            return false;
        }
        return super.canTarget(target);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Override
    @Nullable
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.getEntityWorld().isClient()) {
            cryParticleTick++;
            if (cryParticleTick >= 8) {
                cryParticleTick = 0;
                this.getEntityWorld().addParticleClient(
                        hasBrimstone() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.FALLING_WATER,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.4,
                        this.getEyeY() - 0.08,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
                        0.0, -0.05, 0.0
                );
            }
        } else if (hasHolyMantle() && this.age % 120 == 0) {
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 140, 0, true, false));
        }
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (this.attackCooldown > 0) {
            return;
        }
        int delay = hasSadOnion() ? 8 : (hasPolyphemus() ? 22 : 14);
        this.attackCooldown = delay;

        if (!canTarget(target)) {
            return;
        }

        World world = this.getEntityWorld();
        if (hasBrimstone() && world instanceof ServerWorld serverWorld) {
            fireBrimstoneLaser(serverWorld, target);
            return;
        }

        float damage = 4.5f;
        if (hasSacredHeart()) damage += 5.5f;
        if (hasPolyphemus()) damage += 7.0f;
        if (hasGrowthHormones()) damage += 2.0f;
        if (hasCricketsHead()) damage *= 1.5f;

        boolean homing = hasSacredHeart() || hasSpoonBender();

        TearEntity tear = new TearEntity(world, this);
        tear.setTearDamage(damage);
        tear.setHoming(homing);
        tear.setPoisonous(hasScorpio());
        tear.setBig(hasPolyphemus());

        double dx = target.getX() - this.getX();
        double dy = target.getBodyY(0.5) - tear.getY();
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        tear.setVelocity(dx, dy + distance * 0.1, dz, homing ? 1.5f : 1.4f, homing ? 1.0f : 2.5f);
        this.playSound(SoundEvents.ENTITY_SNOWBALL_THROW, 0.9f, hasPolyphemus() ? 0.7f : 1.2f);
        world.spawnEntity(tear);
    }

    private void fireBrimstoneLaser(ServerWorld world, LivingEntity primaryTarget) {
        boolean synergy = hasSacredHeart() || hasSpoonBender();
        float damage = synergy ? 18.0f : 9.0f;
        if (hasPolyphemus()) damage += 6.0f;
        if (hasGrowthHormones()) damage += 2.5f;
        if (hasCricketsHead()) damage *= 1.5f;

        Vec3d start = new Vec3d(this.getX(), this.getEyeY() - 0.1, this.getZ());
        Vec3d targetPos = new Vec3d(primaryTarget.getX(), primaryTarget.getBodyY(0.5), primaryTarget.getZ());
        Vec3d dir = targetPos.subtract(start).normalize();

        double maxDist = 18.0;
        Set<LivingEntity> hitEntities = new HashSet<>();

        for (double d = 0.5; d <= maxDist; d += 0.45) {
            Vec3d p = start.add(dir.multiply(d));
            if (synergy) {
                world.spawnParticles(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.01);
                world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.0);
            } else {
                world.spawnParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, 0.06, 0.06, 0.06, 0.01);
                world.spawnParticles(ParticleTypes.CRIMSON_SPORE, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.01);
            }

            Box hitBox = new Box(p.x - 0.65, p.y - 0.65, p.z - 0.65, p.x + 0.65, p.y + 0.65, p.z + 0.65);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, hitBox, ent -> ent != this && canTarget(ent))) {
                if (hitEntities.add(e)) {
                    applyLaserDamage(world, e, damage);
                }
            }
        }

        // Sacred Heart + Brimstone synergy: homing chain beams to nearby enemies!
        if (synergy) {
            Box chainBox = primaryTarget.getBoundingBox().expand(7.5);
            List<LivingEntity> nearby = world.getEntitiesByClass(LivingEntity.class, chainBox,
                    e -> e != this && !hitEntities.contains(e) && canTarget(e)
                            && (e instanceof HostileEntity || e == this.getTarget()));
            nearby.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(primaryTarget)));

            int chains = 0;
            for (LivingEntity chained : nearby) {
                if (chains >= 3) break;
                chains++;
                drawBeam(world, targetPos, new Vec3d(chained.getX(), chained.getBodyY(0.5), chained.getZ()));
                applyLaserDamage(world, chained, damage * 0.75f);
            }
        }

        this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.0f, synergy ? 0.65f : 0.85f);
    }

    private void drawBeam(ServerWorld world, Vec3d from, Vec3d to) {
        Vec3d diff = to.subtract(from);
        double len = diff.length();
        Vec3d step = diff.normalize();
        for (double d = 0.3; d <= len; d += 0.4) {
            Vec3d p = from.add(step.multiply(d));
            world.spawnParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.01);
            world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
    }

    private void applyLaserDamage(ServerWorld world, LivingEntity target, float damage) {
        target.damage(world, this.getDamageSources().indirectMagic(this, this.getOwner() != null ? this.getOwner() : this), damage);
        target.setOnFireFor(2);
        if (hasScorpio()) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1));
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        // 1. Taming with The Bible
        if (!this.isTamed() && stack.isOf(IsaacMod.BIBLE_ITEM)) {
            if (!this.getEntityWorld().isClient()) {
                this.setTamed(true, true);
                this.setOwner(player);
                this.navigation.stop();
                this.setTarget(null);
                this.getEntityWorld().sendEntityStatus(this, (byte) 7);
                this.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
                if (!player.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
                player.sendMessage(Text.translatable("message.isaacmod.tamed"), true);
            }
            return ActionResult.SUCCESS;
        }

        // 2. Healing with hearts/apples
        if (stack.isOf(IsaacMod.RED_HEART_ITEM) || stack.isOf(Items.APPLE) || stack.isOf(Items.GOLDEN_APPLE)) {
            if (this.getHealth() < this.getMaxHealth()) {
                if (!this.getEntityWorld().isClient()) {
                    float heal = stack.isOf(IsaacMod.RED_HEART_ITEM) ? 8.0f : 4.0f;
                    this.heal(heal);
                    consumeAndCelebrate(player, stack, ParticleTypes.HEART);
                }
                return ActionResult.SUCCESS;
            }
        }

        if (stack.isOf(IsaacMod.SOUL_HEART_ITEM) || stack.isOf(IsaacMod.GOLDEN_HEART_ITEM)) {
            if (!this.getEntityWorld().isClient()) {
                this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200,
                        stack.isOf(IsaacMod.GOLDEN_HEART_ITEM) ? 2 : 1));
                consumeAndCelebrate(player, stack, ParticleTypes.END_ROD);
            }
            return ActionResult.SUCCESS;
        }

        // 3. Giving artifacts to tamed Isaac
        if (this.isTamed() && this.isOwner(player)) {
            if (tryEquipArtifact(player, stack)) {
                return ActionResult.SUCCESS;
            }
            if (stack.isEmpty()) {
                if (!this.getEntityWorld().isClient()) {
                    this.setSitting(!this.isSitting());
                    this.jumping = false;
                    this.navigation.stop();
                    this.setTarget(null);
                }
                return ActionResult.SUCCESS;
            }
        }

        return super.interactMob(player, hand);
    }

    private boolean tryEquipArtifact(PlayerEntity player, ItemStack stack) {
        if (stack.isOf(IsaacMod.BRIMSTONE_ITEM) && !hasBrimstone()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(BRIMSTONE, true);
                consumeAndCelebrate(player, stack, ParticleTypes.FLAME);
                player.sendMessage(Text.translatable(hasSacredHeart()
                        ? "message.isaacmod.synergy_brim_sacred"
                        : "message.isaacmod.artifact_brimstone"), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.SACRED_HEART_ITEM) && !hasSacredHeart()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(SACRED_HEART, true);
                EntityAttributeInstance hp = this.getAttributeInstance(EntityAttributes.MAX_HEALTH);
                if (hp != null) hp.setBaseValue(hp.getBaseValue() + 12.0);
                this.heal(12.0f);
                consumeAndCelebrate(player, stack, ParticleTypes.END_ROD);
                player.sendMessage(Text.translatable(hasBrimstone()
                        ? "message.isaacmod.synergy_brim_sacred"
                        : "message.isaacmod.artifact_sacred_heart"), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.SPOON_BENDER_ITEM) && !hasSpoonBender()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(SPOON_BENDER, true);
                consumeAndCelebrate(player, stack, ParticleTypes.WITCH);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.POLYPHEMUS_ITEM) && !hasPolyphemus()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(POLYPHEMUS, true);
                consumeAndCelebrate(player, stack, ParticleTypes.ENCHANT);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.SAD_ONION_ITEM) && !hasSadOnion()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(SAD_ONION, true);
                consumeAndCelebrate(player, stack, ParticleTypes.SPLASH);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.CRICKETS_HEAD_ITEM) && !hasCricketsHead()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(CRICKETS_HEAD, true);
                consumeAndCelebrate(player, stack, ParticleTypes.CRIT);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.SCORPIO_ITEM) && !hasScorpio()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(SCORPIO, true);
                consumeAndCelebrate(player, stack, ParticleTypes.ITEM_SLIME);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.HOLY_MANTLE_ITEM) && !hasHolyMantle()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(HOLY_MANTLE, true);
                this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 1));
                consumeAndCelebrate(player, stack, ParticleTypes.END_ROD);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        if (stack.isOf(IsaacMod.GROWTH_HORMONES_ITEM) && !hasGrowthHormones()) {
            if (!this.getEntityWorld().isClient()) {
                this.dataTracker.set(GROWTH_HORMONES, true);
                EntityAttributeInstance spd = this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
                if (spd != null) spd.setBaseValue(0.36);
                consumeAndCelebrate(player, stack, ParticleTypes.HAPPY_VILLAGER);
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
            return true;
        }
        return false;
    }

    private void consumeAndCelebrate(PlayerEntity player, ItemStack stack, net.minecraft.particle.ParticleEffect particle) {
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(particle, this.getX(), this.getY() + 1.1, this.getZ(),
                    14, 0.35, 0.35, 0.35, 0.08);
        }
        this.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.3f);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        view.putBoolean("Brimstone", hasBrimstone());
        view.putBoolean("SacredHeart", hasSacredHeart());
        view.putBoolean("SpoonBender", hasSpoonBender());
        view.putBoolean("Polyphemus", hasPolyphemus());
        view.putBoolean("SadOnion", hasSadOnion());
        view.putBoolean("CricketsHead", hasCricketsHead());
        view.putBoolean("Scorpio", hasScorpio());
        view.putBoolean("HolyMantle", hasHolyMantle());
        view.putBoolean("GrowthHormones", hasGrowthHormones());
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        this.dataTracker.set(BRIMSTONE, view.getBoolean("Brimstone", false));
        this.dataTracker.set(SACRED_HEART, view.getBoolean("SacredHeart", false));
        this.dataTracker.set(SPOON_BENDER, view.getBoolean("SpoonBender", false));
        this.dataTracker.set(POLYPHEMUS, view.getBoolean("Polyphemus", false));
        this.dataTracker.set(SAD_ONION, view.getBoolean("SadOnion", false));
        this.dataTracker.set(CRICKETS_HEAD, view.getBoolean("CricketsHead", false));
        this.dataTracker.set(SCORPIO, view.getBoolean("Scorpio", false));
        this.dataTracker.set(HOLY_MANTLE, view.getBoolean("HolyMantle", false));
        this.dataTracker.set(GROWTH_HORMONES, view.getBoolean("GrowthHormones", false));
    }

    @Override
    protected void dropLoot(ServerWorld world, DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(world, damageSource, causedByPlayer);
        this.dropItem(world, IsaacMod.TEAR_ITEM);
        if (this.random.nextFloat() < 0.35f) this.dropItem(world, IsaacMod.RED_HEART_ITEM);
        if (this.random.nextFloat() < 0.08f) this.dropItem(world, IsaacMod.D6_ITEM);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_GHAST_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PLAYER_DEATH;
    }
}
