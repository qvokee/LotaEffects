package com.nxst.lotaeffects.events;

import com.nxst.lotaeffects.LotaEffects;
import com.nxst.lotaeffects.core.init.EffectInit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = LotaEffects.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        LivingEntity expiredEntity = event.getEntity();
        var effectInstance = event.getEffectInstance();

        if (effectInstance.getEffect() == EffectInit.FREEZE.get()) {
            double radius = 7.0;

            AABB area = expiredEntity.getBoundingBox().inflate(radius);
            List<LivingEntity> nearbyEntities = expiredEntity.level().getEntitiesOfClass(LivingEntity.class, area);

            for (LivingEntity nearbyEntity : nearbyEntities) {
                if (nearbyEntity instanceof Player) {
                    continue;
                }

                if (nearbyEntity == expiredEntity || !nearbyEntity.isAlive()) {
                    continue;
                }
                nearbyEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 4));
            }
        }
        else if (effectInstance.getEffect() == EffectInit.EXPLOSIVE_POISON.get()) {
            double radius = 7.0;

            AABB area = expiredEntity.getBoundingBox().inflate(radius);
            List<LivingEntity> nearbyEntities = expiredEntity.level().getEntitiesOfClass(LivingEntity.class, area);

            for (LivingEntity nearbyEntity : nearbyEntities) {
                if (nearbyEntity instanceof Player) {
                    continue;
                }

                if (nearbyEntity == expiredEntity || !nearbyEntity.isAlive()) {
                    continue;
                }
                nearbyEntity.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
            }
        }
    }
}