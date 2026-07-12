package net.mcreator.yu.util.util;

import sun.misc.Unsafe;

import java.lang.reflect.Field;

public class MyUnsafe {
    public static boolean canGetUnsafe = false;
    public static Unsafe unsafe;

    public static void replaceClass(Object o,Class clazz) {
        if (o == null)
            throw new NullPointerException("object == null");
        if (clazz == null)
            throw new NullPointerException("clazz == null");
        try {
            int class_ptr = getUnsafe().getIntVolatile(getUnsafe().allocateInstance(clazz),getUnsafe().addressSize());
            getUnsafe().putIntVolatile(o,getUnsafe().addressSize(),class_ptr);

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public static Unsafe getUnsafe() {
        canGetUnsafe = true;
        if (unsafe == null) {
            try {
                Field field = Unsafe.class.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                unsafe = (Unsafe) field.get(null);
            } catch (Exception e) {
                return null;
            }
        }else {
            canGetUnsafe = false;
        }
        return unsafe;
    }
}
