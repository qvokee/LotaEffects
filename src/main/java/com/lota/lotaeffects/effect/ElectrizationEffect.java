package com.nxst.lotaeffects.effect;

import com.nxst.lotaeffects.core.init.EffectInit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public class ElectrizationEffect extends MobEffect {
    private static final String START_TICK_KEY = "lotaeffects.electrizationStartTick";
    private static final String SPREAD_DONE_KEY = "lotaeffects.electrizationSpreadDone";
    private static final String LAST_DURATION_KEY = "lotaeffects.electrizationLastDuration";
    private static final int DOT_INTERVAL_TICKS = 20;
    private static final int STUN_DELAY_TICKS = 40;
    private static final int STUN_DURATION_TICKS = 10;
    private static final int STUN_CYCLE_TICKS = STUN_DELAY_TICKS + STUN_DURATION_TICKS;
    private static final int SPREAD_DELAY_TICKS = 20;
    private static final int SPREAD_RADIUS = 8;
    private static final int SPREAD_TARGET_COUNT = 2;

    public ElectrizationEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) {
            return;
        }

        MobEffectInstance activeEffect = entity.getEffect(EffectInit.ELECTRIZATION.get());
        if (activeEffect == null) {
            return;
        }

        CompoundTag persistentData = entity.getPersistentData();
        long gameTime = entity.level().getGameTime();
        initializeCycleIfNeeded(persistentData, gameTime, activeEffect.getDuration());

        long elapsedTicks = gameTime - persistentData.getLong(START_TICK_KEY);
        applyDamageOverTime(entity, amplifier, elapsedTicks);
        applyStunCycle(entity, amplifier, elapsedTicks);
        spreadToNearestTargets(entity, amplifier, elapsedTicks, persistentData);
    }

    private void initializeCycleIfNeeded(CompoundTag persistentData, long gameTime, int duration) {
        int previousDuration = persistentData.getInt(LAST_DURATION_KEY);
        if (!persistentData.contains(START_TICK_KEY) || duration > previousDuration) {
            persistentData.putLong(START_TICK_KEY, gameTime);
            persistentData.putBoolean(SPREAD_DONE_KEY, false);
        }
        persistentData.putInt(LAST_DURATION_KEY, duration);
    }

    private void applyDamageOverTime(LivingEntity entity, int amplifier, long elapsedTicks) {
        if (elapsedTicks > 0 && elapsedTicks % DOT_INTERVAL_TICKS == 0) {
            float periodicDamage = 1.0F + amplifier * 0.5F;
            entity.hurt(entity.damageSources().magic(), periodicDamage);
        }
    }

    private void applyStunCycle(LivingEntity entity, int amplifier, long elapsedTicks) {
        int cycleTick = (int) (elapsedTicks % STUN_CYCLE_TICKS);
        boolean inStunWindow = cycleTick >= STUN_DELAY_TICKS;

        if (!inStunWindow) {
            return;
        }

        entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
        entity.hurtMarked = true;
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2, 2, true, false, false));

        if (cycleTick == STUN_DELAY_TICKS) {
            float stunDamage = 3.0F + amplifier;
            entity.hurt(entity.damageSources().magic(), stunDamage);
        }
    }

    private void spreadToNearestTargets(LivingEntity source, int amplifier, long elapsedTicks, CompoundTag persistentData) {
        if (persistentData.getBoolean(SPREAD_DONE_KEY) || elapsedTicks < SPREAD_DELAY_TICKS) {
            return;
        }

        persistentData.putBoolean(SPREAD_DONE_KEY, true);

        AABB area = source.getBoundingBox().inflate(SPREAD_RADIUS);
        List<LivingEntity> nearbyEntities = source.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target.isAlive() && target != source && !(target instanceof Player));

        nearbyEntities.sort(Comparator.comparingDouble(target -> target.distanceToSqr(source)));

        int spreadCount = 0;
        for (LivingEntity target : nearbyEntities) {
            if (target.hasEffect(EffectInit.ELECTRIZATION.get())) {
                continue;
            }

            target.addEffect(new MobEffectInstance(EffectInit.ELECTRIZATION.get(), 200, amplifier));
            spreadCount++;

            if (spreadCount >= SPREAD_TARGET_COUNT) {
                break;
            }
        }
    }

    @Override
    public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
        CompoundTag persistentData = entity.getPersistentData();
        persistentData.remove(START_TICK_KEY);
        persistentData.remove(SPREAD_DONE_KEY);
        persistentData.remove(LAST_DURATION_KEY);
        super.removeAttributeModifiers(entity, attributeMap, amplifier);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
