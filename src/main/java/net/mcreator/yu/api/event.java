/*package net.mcreator.yu.api;

import net.mcreator.yu.YuMod;
import net.mcreator.yu.item.Yu1Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = YuMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class event {
    @SubscribeEvent
    public static void out(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getEntity().getMainHandItem();
        Level level = event.getEntity().getCommandSenderWorld();
        Player player = event.getEntity();

        // 仅在服务端生成实体
        if (level.isClientSide) return;

        if (stack.getItem() instanceof Yu1Item) {
            int count = 100; // 想要生成的闪电数量，可调整
            for (int i = 0; i < count; i++) {
                LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(level);
                if (lightningBolt != null) {
                    // 设置名称为 "test" 以匹配 Mixin 中的条件
                    lightningBolt.setCustomName(Component.literal("test"));
                    lightningBolt.setVisualOnly(true);

                    // 在玩家周围 30 格内随机选择位置
                    double offsetX = (level.random.nextDouble() - 0.5) * 200; // -30 ~ 30
                    double offsetY = (level.random.nextDouble() - 0.5) * 20; // 纵向范围适当缩小，避免过高/过低
                    double offsetZ = (level.random.nextDouble() - 0.5) * 60;
                    double x = player.getX() + offsetX;
                    double y = player.getY() + offsetY;
                    double z = player.getZ() + offsetZ;

                    lightningBolt.setPos(x, y, z);

                    level.addFreshEntity(lightningBolt);
                }
            }
        }
    }
}*/