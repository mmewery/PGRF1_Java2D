package fill;


public class CheckeredPattern implements PatternFiller {

    @Override
    public int getPatternColor(int x, int y) {
        if (((x / 8) + (y / 8)) % 2 == 0) {
            return 0xffffff;
        } else {
            return 0x00ffff;
        }
    }
}