package com.Aquarius_2026.CheatCraft.cheat_craft_mod.main;

import com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi.cheat_craft_mod_items;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi.cheat_craft_mod_sounds;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi.tab.CheatCraftMODTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("cheat_craft_mod")
public class CheatCraftMOD {
    public static final String MOD_ID = "cheat_craft_mod";

    public CheatCraftMOD() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        // 各種レジストリ（登録所）をシステムに一斉登録
        cheat_craft_mod_items.ITEMS.register(bus);
        CheatCraftMODTabs.MOD_TABS.register(bus);
        cheat_craft_mod_sounds.SOUNDS.register(bus);
    }
}
