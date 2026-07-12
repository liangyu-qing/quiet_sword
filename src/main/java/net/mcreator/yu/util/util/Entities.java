package net.mcreator.yu.util.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Entities {
    public static List list = new ArrayList<String>();
    public static EntityLookup entityLookup = new EntityList();
    public static void kill(Entity entity){
        entity.remove(Entity.RemovalReason.KILLED);
        if (entity instanceof LivingEntity living){
            living.setHealth(Float.NEGATIVE_INFINITY);
            living.kill();
            living.hurtTime= Integer.MAX_VALUE;
            living.deathTime=Integer.MAX_VALUE;
            living.setSpeed(0);
            living.removeVehicle();
            for (int i = 1;i<=10;i++){
                living.setHealth(Float.NEGATIVE_INFINITY);
                living.hurtTime= Integer.MAX_VALUE;
                living.deathTime=Integer.MAX_VALUE;
            }
            living.setPos(new Vec3(Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY));
            living.reviveCaps();
        }
    }
    public static void removeFromList(Entity entity){
        TwilightUtil.kill(entity);
    }
}
