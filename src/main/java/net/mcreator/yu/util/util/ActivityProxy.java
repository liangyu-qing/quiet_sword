package net.mcreator.yu.util.util;

import net.minecraft.world.entity.Entity;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class ActivityProxy {
    InvocationHandler stu;
    Entity re;
    public Entity ProxyEntity(Entity entity){
      Class[] interfacee =  entity.getClass().getInterfaces();
      for (Class i: interfacee) {
          if (i.getName().equals("IForgeEntity")) {
              stu = new InvocationHandler() {
                  @Override
                  public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                      if (method.getName().equals("isAddedToWorld"))
                          return false;
                      return method.invoke(entity, args);
                  }
              };
              re= (Entity) Proxy.newProxyInstance(entity.getClass().getClassLoader(), new Class[]{i},stu);
              break;
          }
      }
        return re;
    }
}
