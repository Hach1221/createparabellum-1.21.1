package com.hachirouwu.createparabellum;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IItemExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RevolverItem extends Item implements IItemExtension {

    public static final float BULLET_SPEED = 160.0f;
    public static final float BULLET_SPREAD = 0.5f;
    public static final float BASE_DAMAGE = 10.0f;
    public static final int COOLDOWN_TICKS = 15;
    private static final double SONIC_RANGE = 20.0;

    public RevolverItem(Properties properties) {
        super(properties);
    }

    // ------------------------------------------------------------
    // In‑hand use
    // ------------------------------------------------------------
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift + right‑click → extract the last bullet and drop it
        if (player.isShiftKeyDown()) {
            CylinderContents contents = stack.getOrDefault(ModDataComponents.CYLINDER_CONTENTS.get(), CylinderContents.empty());
            if (!contents.isEmpty()) {
                if (!level.isClientSide) {
                    CylinderContents mutable = CylinderContents.of(NonNullList.copyOf(contents.items()));
                    ItemStack extracted = mutable.extractOne();
                    stack.set(ModDataComponents.CYLINDER_CONTENTS.get(), mutable);
                    player.drop(extracted, false);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.REVOLVER_UNLOAD_ONE.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);

        CylinderContents contents = stack.getOrDefault(ModDataComponents.CYLINDER_CONTENTS.get(), CylinderContents.empty());

        // Dry fire when empty (all modes)
        if (contents.isEmpty()) {
            if (level.isClientSide) {
                level.playSound(player, player.getX(), player.getY(), player.getZ(),
                        ModSounds.REVOLVER_DRY_FIRE.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
            }
            return InteractionResultHolder.fail(stack);
        }

        // Always consume from cylinder
        CylinderContents newContents = CylinderContents.of(NonNullList.copyOf(contents.items()));
        ItemStack nextBullet = newContents.extractOne();
        AmmoType ammoToFire = getAmmoTypeFromStack(nextBullet);

        if (ammoToFire == null) return InteractionResultHolder.fail(stack);

        stack.set(ModDataComponents.CYLINDER_CONTENTS.get(), newContents);

        if (!level.isClientSide) {
            var enchReg = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            int power = EnchantmentHelper.getItemEnchantmentLevel(enchReg.getHolderOrThrow(Enchantments.POWER), stack);
            int punch = EnchantmentHelper.getItemEnchantmentLevel(enchReg.getHolderOrThrow(Enchantments.PUNCH), stack);
            float dmg = BASE_DAMAGE + power * 1.5f;

            if (ammoToFire == AmmoType.SONIC) {
                fireSonicBoom(level, player, dmg);
            } else {
                fireBullet(level, player, ammoToFire, dmg, punch);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.REVOLVER_FIRE.get(), SoundSource.PLAYERS, 3.0f, 1.0f);
            }
            spawnSmokeParticles((ServerLevel) level, player);
        }

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.consume(stack);
    }

    private void fireSonicBoom(Level level, Player player, float damage) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.REVOLVER_FIRE_SONIC.get(), SoundSource.PLAYERS, 3.0f, 1.0f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3.0f, 1.0f);

        Vec3 start = player.getEyePosition(1.0F);
        Vec3 lookVec = player.getLookAngle();
        Vec3 end = start.add(lookVec.scale(SONIC_RANGE));
        Vec3 offsetToTarget = end.subtract(start);
        Vec3 direction = offsetToTarget.normalize();

        Set<Entity> hitEntities = new HashSet<>();
        int maxSteps = Mth.floor(offsetToTarget.length()) + 7;
        for (int i = 1; i < maxSteps; i++) {
            Vec3 particlePos = start.add(direction.scale(i));
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, particlePos.x, particlePos.y, particlePos.z,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
            AABB checkArea = new AABB(new BlockPos((int) particlePos.x, (int) particlePos.y, (int) particlePos.z)).inflate(2);
            for (Entity entity : level.getEntitiesOfClass(LivingEntity.class, checkArea, e -> !e.is(player) && e.isAlive())) {
                hitEntities.add(entity);
            }
        }

        for (Entity entity : hitEntities) {
            if (entity instanceof LivingEntity living) {
                living.hurt(level.damageSources().sonicBoom(player), damage);
            }
        }
    }

    // ------------------------------------------------------------
    // Inventory insertion (right‑click bullet onto revolver)
    // ------------------------------------------------------------
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack revolverStack, ItemStack otherStack, Slot slot,
                                            ClickAction action, Player player, SlotAccess access) {
        if (action == ClickAction.SECONDARY && slot.mayPickup(player)) {
            CylinderContents contents = revolverStack.getOrDefault(ModDataComponents.CYLINDER_CONTENTS.get(), CylinderContents.empty());
            if (contents.isFull()) return false;

            Item other = otherStack.getItem();
            if (getAmmoTypeFromStack(otherStack) == null) return false;

            CylinderContents newContents = CylinderContents.of(NonNullList.copyOf(contents.items()));
            newContents.insert(other);
            revolverStack.set(ModDataComponents.CYLINDER_CONTENTS.get(), newContents);
            otherStack.shrink(1);

            // Play sound on both sides (never forced sync)
            playInsertSound(player);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------
    // Tooltip
    // ------------------------------------------------------------
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipComponents, flag);
        CylinderContents contents = stack.getOrDefault(ModDataComponents.CYLINDER_CONTENTS.get(), CylinderContents.empty());
        if (!contents.isEmpty()) {
            tooltipComponents.add(Component.translatable("tooltip.createparabellum.cylinder.contents")
                    .withStyle(ChatFormatting.GRAY));
            for (ItemStack bullet : contents.items()) {
                if (!bullet.isEmpty()) {
                    ChatFormatting colour = getBulletColour(bullet);
                    tooltipComponents.add(
                            Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY)
                                    .append(bullet.getHoverName().copy().withStyle(colour))
                    );
                }
            }
        }
    }

    private ChatFormatting getBulletColour(ItemStack bullet) {
        return switch (getAmmoTypeFromStack(bullet)) {
            case COPPER -> ChatFormatting.GOLD;
            case ZINC -> ChatFormatting.AQUA;
            case SCRAP -> ChatFormatting.DARK_RED;
            case HELLFIRE -> ChatFormatting.YELLOW;
            case TRANQUILIZER -> ChatFormatting.GREEN;
            case SONIC -> ChatFormatting.DARK_AQUA;
            default -> ChatFormatting.WHITE;
        };
    }

    // ------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------
    private AmmoType getAmmoTypeFromStack(ItemStack stack) {
        Item item = stack.getItem();
        if (item == ModItems.COPPER_ROUND.get()) return AmmoType.COPPER;
        if (item == ModItems.ZINC_ROUND.get()) return AmmoType.ZINC;
        if (item == ModItems.SCRAP_ROUND.get()) return AmmoType.SCRAP;
        if (item == ModItems.HELLFIRE_ROUND.get()) return AmmoType.HELLFIRE;
        if (item == ModItems.TRANQUILIZER_ROUND.get()) return AmmoType.TRANQUILIZER;
        if (item == ModItems.SONIC_ROUND.get()) return AmmoType.SONIC;
        return null;
    }

    private void fireBullet(Level level, Player player, AmmoType ammoType, float damage, int punch) {
        Vec3 look = player.getLookAngle();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(0.5));
        Vec3 direction = applySpread(look, player.getRandom(), BULLET_SPREAD);
        BulletEntity bullet = new BulletEntity(level, player, damage, ammoType);
        bullet.setPunchLevel(punch);
        bullet.setPos(spawnPos);
        bullet.setDeltaMovement(direction.scale(BULLET_SPEED / 20f));
        level.addFreshEntity(bullet);
        level.gameEvent(GameEvent.PROJECTILE_SHOOT, bullet.position(), GameEvent.Context.of(player));
    }

    private Vec3 applySpread(Vec3 dir, net.minecraft.util.RandomSource random, float spreadDegrees) {
        if (spreadDegrees <= 0) return dir;
        float rad = (float) Math.toRadians(spreadDegrees);
        float error = rad * (float) random.nextGaussian() * 0.5f;
        Vec3 axis = dir.y() == 1.0 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = dir.cross(axis).normalize();
        Vec3 v = dir.cross(u).normalize();
        float angle = (float) (random.nextFloat() * 2 * Math.PI);
        Vec3 offset = u.scale(Math.sin(error) * Math.cos(angle))
                .add(v.scale(Math.sin(error) * Math.sin(angle)));
        return dir.scale(Math.cos(error)).add(offset).normalize();
    }

    private void spawnSmokeParticles(ServerLevel level, Player player) {
        Vec3 look = player.getLookAngle();
        Vec3 pos = player.getEyePosition().add(look.scale(0.8));
        for (int i = 0; i < 4; i++) {
            level.sendParticles(ParticleTypes.SMALL_FLAME, pos.x, pos.y, pos.z, 1,
                    look.x * 0.1, look.y * 0.1, look.z * 0.1, 0.08);
        }
    }

    private void playInsertSound(Player player) {
        // Play client‑side immediately, server‑side for other players
        player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
                ModSounds.REVOLVER_LOAD.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
    }

    // ------------------------------------------------------------
    // Other overrides
    // ------------------------------------------------------------
    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

    @Override
    public boolean isEnchantable(ItemStack stack) { return true; }

    @Override
    public int getEnchantmentValue() { return 14; }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.CYLINDER.get();
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value().isSupportedItem(stack) || super.isPrimaryItemFor(stack, enchantment);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value().isSupportedItem(stack) || super.supportsEnchantment(stack, enchantment);
    }
}