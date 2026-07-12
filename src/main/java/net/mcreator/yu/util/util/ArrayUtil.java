package net.mcreator.yu.util.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ArrayUtil {
    public static void main(String[] args) {
       //输入数组数字数量
        Scanner scanner = new Scanner(System.in);
        int i = scanner.nextInt();
        List array = new ArrayList<Integer>();
        for (int m = 0;m<=i;m++) {
            //输入数组数字内容
            int i2 = scanner.nextInt();
            array.add(i);
        }
    }
}
