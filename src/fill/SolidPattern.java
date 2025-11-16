package fill;

public class SolidPattern implements PatternFiller {
    private final int color;

    public SolidPattern(int color) {
        this.color = color;
    }

    @Override
    public int getPatternColor(int x, int y) {
        return color;
    }
}
