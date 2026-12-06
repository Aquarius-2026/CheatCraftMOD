package com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class cheat_craft_mod_sounds {
    // サウンド用の登録所（レジストリ）を作成
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "cheat_craft_mod");

    // 発砲音の登録（ゲーム内ID: cheat_craft_mod:gun_fire）
    public static final RegistryObject<SoundEvent> GUN_FIRE = SOUNDS.register("gun_fire",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("cheat_craft_mod", "gun_fire")));

    // リロード音の登録（ゲーム内ID: cheat_craft_mod:gun_reload）
    public static final RegistryObject<SoundEvent> GUN_RELOAD = SOUNDS.register("gun_reload",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("cheat_craft_mod", "gun_reload")));
}
