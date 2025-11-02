package com.nxst.lotaeffects.effect;

import com.nxst.lotaeffects.LotaEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class AuraOfHealingEffect extends MobEffect {
    public AuraOfHealingEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide() && entity.tickCount % 20 == 0) {
            double radius = 8.0;
            AABB area = entity.getBoundingBox().inflate(radius);

            List<Player> nearbyPlayers = entity.level().getEntitiesOfClass(Player.class, area);

            for (Player player : nearbyPlayers) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
            }
        }
        super.applyEffectTick(entity, amplifier);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}