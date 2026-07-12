
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.yu.init;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.screens.MenuScreens;

import net.mcreator.yu.client.gui.YumoguiScreen;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class YuModScreens {
	@SubscribeEvent
	public static void clientLoad(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			if (YuModMenus.YUMOGUI.isPresent()) {
				MenuScreens.register(YuModMenus.YUMOGUI.get(), YumoguiScreen::new);
			}
		});
	}
}
