package com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi;

import com.Aquarius_2026.CheatCraft.cheat_craft_mod.item.ItemCheatSword;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.item.ItemGun;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.item.ItemMultiTool;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.main.CheatCraftMOD;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class cheat_craft_mod_items {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CheatCraftMOD.MOD_ID);

    public static final RegistryObject<Item> GUN = ITEMS.register("gun", ItemGun::new);
    public static final RegistryObject<Item> MULTI_TOOL = ITEMS.register("multi_tool", ItemMultiTool::new);
    public static final RegistryObject<Item> SWORD = ITEMS.register("sword", ItemCheatSword::new);
}
