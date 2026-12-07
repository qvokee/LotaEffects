package com.nxst.lotaeffects.core.init;

import com.nxst.lotaeffects.LotaEffects;
import com.nxst.lotaeffects.effect.AuraOfHealingEffect;
import com.nxst.lotaeffects.effect.ElectrizationEffect;
import com.nxst.lotaeffects.effect.ExplosivePoisonEffect;
import com.nxst.lotaeffects.effect.FreezeEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class EffectInit {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, LotaEffects.MOD_ID);

    public static final RegistryObject<MobEffect> FREEZE = MOB_EFFECTS.register("explosive_freeze",
            () -> new FreezeEffect(MobEffectCategory.HARMFUL, 0x88c0f7));

    public static final RegistryObject<MobEffect> EXPLOSIVE_POISON = MOB_EFFECTS.register("explosive_poison",
            () -> new ExplosivePoisonEffect(MobEffectCategory.HARMFUL, 0x3d6615));

    public static final RegistryObject<MobEffect> AURA_OF_HEALING = MOB_EFFECTS.register("aura_of_healing",
            () -> new AuraOfHealingEffect(MobEffectCategory.BENEFICIAL, 0xf274b7));

    public static final RegistryObject<MobEffect> ELECTRIZATION = MOB_EFFECTS.register("electrization",
            () -> new ElectrizationEffect(MobEffectCategory.HARMFUL, 0x79e0f5));


    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
