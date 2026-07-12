package net.mcreator.yu.util.util.client;


/**
 * ColourARGB类继承自Colour类，用于表示带有Alpha通道的ARGB颜色值
 * ARGB分别代表Alpha(透明度)、Red(红色)、Green(绿色)、Blue(蓝色)四个颜色通道
 */
public class ColourARGB extends Colour {

    /**
     * 通过一个整数值构造ARGB颜色对象
     * @param colour 包含ARGB信息的整数值，其中A通道占据最高8位，R通道次之，然后是G和B通道
     */
    public ColourARGB(int colour) {
        super((colour >> 16) & 0xFF, (colour >> 8) & 0xFF, colour & 0xFF, (colour >> 24) & 0xFF);
    }

    /**
     * 分别通过A、R、G、B四个通道的值构造ARGB颜色对象
     * @param a Alpha通道值(0-255)
     * @param r 红色通道值(0-255)
     * @param g 绿色通道值(0-255)
     * @param b 蓝色通道值(0-255)
     */
    public ColourARGB(int a, int r, int g, int b) {
        super(r, g, b, a);
    }

    /**
     * 通过已有的ARGB颜色对象构造新的颜色对象
     * @param colour 已有的ARGB颜色对象
     */
    public ColourARGB(ColourARGB colour) {
        super(colour);
    }

    /**
     * 创建当前颜色对象的副本
     * @return 新的ColourARGB对象，与当前对象具有相同的颜色值
     */
    @Override
    public ColourARGB copy() {
        return new ColourARGB(this);
    }

    /**
     * 通过一个整数值设置当前颜色
     * @param colour 包含ARGB信息的整数值
     * @return 设置后的Colour对象
     */
    @Override
    public Colour set(int colour) {
        return set(new ColourARGB(colour));
    }

    /**
     * 将当前颜色值打包成一个整数值
     * @return 包含ARGB信息的整数值
     */
    @Override
    public int pack() {
        return pack(this);
    }

    /**
     * 将当前颜色值打包成浮点数组
     * @return 包含A、R、G、B四个通道值的浮点数组，每个值在0.0-1.0之间
     */
    @Override
    public float[] packArray() {
        return new float[] { (a & 0xFF) / 255f, (r & 0xFF) / 255f, (g & 0xFF) / 255f, (b & 0xFF) / 255f };
    }

    /**
     * 将一个Colour对象打包成整数值
     * @param colour 要打包的Colour对象
     * @return 包含ARGB信息的整数值
     */
    public static int pack(Colour colour) {
        return (colour.a & 0xFF) << 24 | (colour.r & 0xFF) << 16 | (colour.g & 0xFF) << 8 | (colour.b & 0xFF);
    }
}
