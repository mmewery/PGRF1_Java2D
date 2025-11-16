package fill;


public class CheckeredPattern implements PatternFiller {
    private int color1 = 0xffffff;
    private int color2 = 0x00ffff;
    private int size = 8;

    @Override
    public int getPatternColor(int x, int y) {
        if (((x / size) + (y / size)) % 2 == 0) {
            return color1;
        } else {
            return color2;
        }
    }
}