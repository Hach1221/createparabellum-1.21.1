package com.hachirouwu.createparabellum;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class BulletEntity extends AbstractHurtingProjectile {
    private static final ResourceKey<DamageType> BULLET_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "bullet"));

    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(BulletEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> AMMO_TYPE = SynchedEntityData.defineId(BulletEntity.class, EntityDataSerializers.STRING);

    public static final double GRAVITY = 0.05;
    public static final double AIR_FRICTION = 0.99;
    public static final int LIFETIME = 100;

    private int life = 0;
    private int punchLevel = 0;

    public BulletEntity(EntityType<? extends BulletEntity> type, Level level) {
        super(type, level);
    }

    public BulletEntity(Level level, LivingEntity owner, float damage, AmmoType ammoType) {
        super(ModEntities.BULLET.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        float finalDamage = damage * ammoType.damageMultiplier;
        this.entityData.set(DAMAGE, finalDamage);
        this.entityData.set(AMMO_TYPE, ammoType.name());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DAMAGE, 5.0f);
        builder.define(AMMO_TYPE, AmmoType.COPPER.name());
    }

    public float getDamage() {
        return entityData.get(DAMAGE);
    }

    public AmmoType getAmmoType() {
        return AmmoType.valueOf(entityData.get(AMMO_TYPE));
    }

    public void setPunchLevel(int level) {
        this.punchLevel = level;
    }

    @Override
    public void tick() {
        if (++life > LIFETIME) {
            discard();
            return;
        }

        Vec3 velocity = getDeltaMovement();
        Vec3 from = position();
        Vec3 to = from.add(velocity);

        if (!isInWater()) {
            velocity = velocity.scale(AIR_FRICTION);
        } else {
            velocity = velocity.scale(0.6);
        }
        velocity = velocity.add(0, -GRAVITY, 0);
        setDeltaMovement(velocity);

        HitResult hitResult = level().clip(
                new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)
        );
        if (hitResult.getType() != HitResult.Type.MISS) {
            to = hitResult.getLocation();
        }

        EntityHitResult entityHitResult = findHitEntity(from, to);
        if (entityHitResult != null) {
            hitResult = entityHitResult;
            to = hitResult.getLocation();
        }

        if (hitResult.getType() != HitResult.Type.MISS) {
            if (!level().isClientSide) {
                if (hitResult instanceof EntityHitResult eHit) {
                    onHitEntity(eHit);
                } else if (hitResult instanceof BlockHitResult bHit) {
                    onHitBlock(bHit);
                }
            }
            discard();
            return;
        }

        setPos(to);

        if (level().isClientSide && random.nextInt(2) == 0) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    private EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        EntityHitResult best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity entity : level().getEntities(this, getBoundingBox().expandTowards(getDeltaMovement()).inflate(0.5), this::canHitEntity)) {
            Optional<Vec3> clip = entity.getBoundingBox().clip(start, end);
            if (clip.isEmpty()) {
                double dx = entity.xOld - entity.getX();
                double dy = entity.yOld - entity.getY();
                double dz = entity.zOld - entity.getZ();
                clip = entity.getBoundingBox().move(-dx, -dy, -dz).clip(start, end);
            }
            if (clip.isPresent()) {
                double dist = start.distanceToSqr(clip.get());
                if (dist < bestDist) {
                    best = new EntityHitResult(entity, clip.get());
                    bestDist = dist;
                }
            }
        }
        return best;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity hitEntity = result.getEntity();
        if (hitEntity == getOwner()) return;

        DamageSource source = level().damageSources().source(BULLET_DAMAGE, this, getOwner());
        float damage = getDamage();
        if (!(hitEntity instanceof LivingEntity livingTarget)) {
            hitEntity.hurt(source, damage);
        } else {
            float finalDamage = applyArmorPiercing(livingTarget, damage);
            livingTarget.hurt(source, finalDamage);

            if (punchLevel > 0) {
                double knockbackStrength = punchLevel * 0.5 + 0.5;
                Vec3 knockback = getDeltaMovement().normalize().scale(knockbackStrength);
                if (knockback.lengthSqr() > 0) {
                    livingTarget.push(knockback.x, 0.1, knockback.z);
                }
            }

            getAmmoType().applyEffect(level(), livingTarget, this);
        }
        level().gameEvent(GameEvent.PROJECTILE_LAND, this.position(), GameEvent.Context.of(this.getOwner()));
    }

    private float applyArmorPiercing(LivingEntity target, float rawDamage) {
        AmmoType ammoType = getAmmoType();
        if (ammoType.armorPiercingFactor <= 0) return rawDamage;
        double armor = target.getAttributeValue(Attributes.ARMOR);
        double toughness = target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        if (armor <= 0) return rawDamage;

        double effectiveArmor = armor * (1.0 - ammoType.armorPiercingFactor);
        double reduction = effectiveArmor / 5.0;
        reduction = Math.min(20.0, Math.max(effectiveArmor / 5.0, effectiveArmor - (4.0 * rawDamage) / (toughness + 8.0)));
        return Math.max(0, rawDamage * (1.0f - (float)(reduction / 25.0)));
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!level().isClientSide) {
            BlockPos pos = result.getBlockPos();
            BlockState state = level().getBlockState(pos);
            AmmoType ammo = getAmmoType();

            // Tranquilizer rounds do nothing to blocks
            if (ammo == AmmoType.TRANQUILIZER) {
                discard();
                level().gameEvent(GameEvent.PROJECTILE_LAND, result.getLocation(), GameEvent.Context.of(this.getOwner()));
                return;
            }

            // Destroy blocks with hardness <= 0.3 (glass, glowstone, etc.)
            float hardness = state.getDestroySpeed(level(), pos);
            if (hardness >= 0 && hardness <= 0.3f) {
                level().destroyBlock(pos, false, getOwner() instanceof Player player ? player : null);
            }

            discard();
            level().gameEvent(GameEvent.PROJECTILE_LAND, result.getLocation(), GameEvent.Context.of(this.getOwner()));
        } else {
            Vec3 loc = result.getLocation();
            level().addParticle(ParticleTypes.CRIT, loc.x, loc.y, loc.z, 0, 0, 0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", life);
        tag.putFloat("Damage", getDamage());
        tag.putString("AmmoType", getAmmoType().name());
        tag.putInt("PunchLevel", punchLevel);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        life = tag.getInt("Life");
        entityData.set(DAMAGE, tag.getFloat("Damage"));
        entityData.set(AMMO_TYPE, tag.getString("AmmoType"));
        punchLevel = tag.getInt("PunchLevel");
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !target.is(getOwner());
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }
}