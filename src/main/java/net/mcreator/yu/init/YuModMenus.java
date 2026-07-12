
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.yu.init;

import net.mcreator.yu.item.Yu1Item;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.extensions.IForgeMenuType;

import net.minecraft.world.inventory.MenuType;

import net.mcreator.yu.world.inventory.YumoguiMenu;
import net.mcreator.yu.YuMod;

public class YuModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, YuMod.MODID);
	public static final RegistryObject<MenuType<YumoguiMenu>> YUMOGUI = REGISTRY.register("yumogui", () -> IForgeMenuType.create(YumoguiMenu::new));
}
