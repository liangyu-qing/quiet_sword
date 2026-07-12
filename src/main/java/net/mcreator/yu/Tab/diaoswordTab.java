package net.mcreator.yu.Tab; // 替换为你的模组包名（例：net.yourname.yourmodid.tab）

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

// 导入你的模组核心类（存放MODID）
import net.mcreator.yu.YuMod;
// 导入你的物品注册类
import net.mcreator.yu.init.yumoditem;
// 可选：如果使用彩虹文字工具类则保留，否则删除
import net.mcreator.yu.RainbowText;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用的创意模式物品栏标签模板
 * 适配 Forge 1.20.1，可直接复用并替换占位符
 */
public class diaoswordTab{
    public static final List<RegistryObject<Item>> ACCEPT_ITEM = new ArrayList<>(); // ===================== 核心配置（需替换所有占位符） =====================
    public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, YuMod.MODID);
    public static final RegistryObject<CreativeModeTab> DIAO = REGISTRY.register("diao",
            () -> CreativeModeTab.builder().title(Component.literal(RainbowText.makeColour("刃"))).icon(() -> new ItemStack(yumoditem.YU_SWORD.get())).displayItems((parameters, tabData) -> {
                tabData.accept(yumoditem.YU_SWORD.get());
                tabData.accept(yumoditem.BAIE.get());
            }).withBackgroundLocation(new ResourceLocation(YuMod.MODID, "textures/tab/tab2.png")).withTabsImage(new ResourceLocation("yumod","textures/071.png")).build());
}