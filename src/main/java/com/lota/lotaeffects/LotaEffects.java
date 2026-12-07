package com.nxst.lotaeffects;

import com.nxst.lotaeffects.core.init.EffectInit;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(LotaEffects.MOD_ID)
public class LotaEffects {
    public static final String MOD_ID = "lotaeffects";

    public LotaEffects() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        EffectInit.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}