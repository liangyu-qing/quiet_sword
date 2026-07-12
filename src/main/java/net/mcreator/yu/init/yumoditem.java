package net.mcreator.yu.init;


import net.mcreator.yu.Tab.diaoswordTab;
import net.mcreator.yu.YuMod;
import net.mcreator.yu.api.BaseItem;
import net.mcreator.yu.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;


import java.util.function.Function;
import java.util.function.Supplier;

public class yumoditem {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, YuMod.MODID);

    //curios
    public static final RegistryObject<Item> YU_SWORD = ITEMS.register("yu_sword",Yu1Item::new);

    public static final RegistryObject<Item> HHO = item("hho", HhoItem::new);
    public static final RegistryObject<Item> BAIE = item("baie", net.mcreator.yu.item.BAIE::new);
    public static final RegistryObject<Item> YUMOHUJI_CHESTPLATE = item("yumohuji_chestplate", () -> new YumohujiItem.Chestplate());

    public static final RegistryObject<Item> YUMO_7 = item("yumo_7", Yumo7Item::new);  // 修正注册名以匹配配方
    public static final RegistryObject<Item> KILL = item("kkill", KkillItem::new);

    // 注册配方中引用的缺失物品
    public static final RegistryObject<Item> KK_1 = item("kk_1");
    public static final RegistryObject<Item> GG_1 = item("gg_1");
    public static final RegistryObject<Item> DIAO = item("diao");  // 战利品表引用的物品


    private static RegistryObject<Item> blockItem(RegistryObject<Block> block) {
        // 关键点：这里创建的是 BlockItem 实例，并将方块对象传入
        Supplier<Item> blockItemSupplier = () -> new BlockItem(block.get(), new Item.Properties());
        // 使用方块的注册名来注册这个 BlockItem
        return ITEMS.register(block.getId().getPath(), blockItemSupplier);
    }

    // 然后，修改 DIAO 物品的注册方式，使用这个新方法


    public static RegistryObject<Item> forge_energy = item("forge_energy", false);
    public static RegistryObject<Item> item(String name) {
        return item(name, true);
    }

    public static RegistryObject<Item> item(String name, boolean exist) {
        return item(name, (e) -> new BaseItem(), exist);
    }

    public static RegistryObject<Item> item(String name, Function<String, Item> item) {
        return item(name, item, true);
    }

    public static RegistryObject<Item> item(String name, Function<String, Item> item, boolean exist) {
        return item(name, () -> item.apply(name), exist);
    }

    public static RegistryObject<Item> item(String name, Supplier<Item> item) {
        return item(name, item, true);
    }

    public static RegistryObject<Item> item(String name, Supplier<Item> item, boolean exist) {
        var regItem = ITEMS.register(name, item);
        if (exist) diaoswordTab.ACCEPT_ITEM.add(regItem);
        return regItem;
    }

}