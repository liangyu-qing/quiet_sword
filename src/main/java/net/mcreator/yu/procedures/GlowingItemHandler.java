package net.mcreator.yu.procedures;


import net.mcreator.yu.init.yumoditem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class GlowingItemHandler {  // 改名避免冲突

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {  // 方法应为 static
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide()) return;

// 判断玩家主手物品是否为指定的剑
        boolean shouldGlow = player.getMainHandItem().is(yumoditem.YU_SWORD.get());

        MobEffectInstance effect = player.getEffect(MobEffects.GLOWING);
        boolean hasEffect = effect != null && effect.getDuration() > 12000;

        if (shouldGlow && !hasEffect) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.GLOWING,
                    MobEffectInstance.INFINITE_DURATION,
                    0, true, false
            ));
        } else if (!shouldGlow && hasEffect) {
            player.removeEffect(MobEffects.GLOWING);
        }
    }
}