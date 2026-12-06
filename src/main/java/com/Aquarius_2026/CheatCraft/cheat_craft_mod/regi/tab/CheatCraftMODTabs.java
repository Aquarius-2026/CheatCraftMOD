package com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi.tab;

import com.Aquarius_2026.CheatCraft.cheat_craft_mod.main.CheatCraftMOD;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi.cheat_craft_mod_items;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class CheatCraftMODTabs {

    public static final DeferredRegister<CreativeModeTab> MOD_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CheatCraftMOD.MOD_ID);

    public static final RegistryObject<CreativeModeTab> CCM_MAIN = MOD_TABS.register("ccm_main",
            ()-> {return CreativeModeTab.builder()
                    .icon(()->new ItemStack(cheat_craft_mod_items.GUN.get()))
                    .title(Component.translatable("itemGroup.ccm_main"))
                    .displayItems((param,output)->{
                        for(Item item:CheatCraftMODMain.items){
                            output.accept(item);
                        }
                    })
                    .build();
            });
}
