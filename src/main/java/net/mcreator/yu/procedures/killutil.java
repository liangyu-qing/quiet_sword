package net.mcreator.yu.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "yu")
public class killutil {

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (shouldProtect(entity)) {
            addToNeverSwordProtectedSet(entity);
        }
    }

    private static void addToNeverSwordProtectedSet(Entity entity) {
        try {
            // 1. 获取 NeverSwordEntityUtil 类
            Class<?> utilClass = Class.forName("cn.xingyun.neversword.util.manager.NeverSwordEntityUtil");

            // 2. 获取静态字段 protecteds
            Field protectedsField = utilClass.getField("protecteds");

            // 3. 获取该字段的值（它是一个 Set<Entity>）
            Set<Entity> protecteds = (Set<Entity>) protectedsField.get(null);

            // 4. 将实体加入集合
            protecteds.add(entity);

        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
            // 处理异常（比如打印日志）
            e.printStackTrace();
        }
    }

    private static boolean shouldProtect(Entity entity) {
        // 你的保护条件，例如：
        return entity instanceof net.minecraft.world.entity.player.Player;
    }
}
