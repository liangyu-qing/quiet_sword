package net.mcreator.yu.util.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.IEventBus;

public class TwilightUtil {
    public static Minecraft minecraft = Minecraft.getInstance();
    private static IEventBus myEventBus =BusBuilder.builder().startShutdown().useModLauncher().build();
    public static IEventBus getEventBus(){
        myEventBus.start();
        return myEventBus;
    }
  /*  public static boolean isEntityShouldBan(Object e){
        return TheTwilightSqear.banEntityList.contains(e.getClass().getName());
    }*/
    public static void kill(Entity entity){

    }
    public static void remove(Entity entity) {

    }

    public static void finallyRemove(Entity target){

    }
    public static void allGameAttack(Entity entity){

    }
    /* @Deprecated */
    @Deprecated
    public static boolean fuckCancel;
    public static void sb(){
        System.out.println("sb!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
    }
    public static void Render(){
        System.out.println("Render!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
    }
}
