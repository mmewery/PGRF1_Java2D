package fill;

import model.Point;
import raster.Raster;

import java.util.OptionalInt;

public class SeedFiller implements Filler {
    private int fillColor;
    private Raster raster;
    private int backgroundColor;
    private int startX, startY;

    public SeedFiller(int startX, int startY, Raster raster, int fillColor) {
        this.startY = startY;
        this.startX = startX;
        this.raster = raster;
        this.fillColor = fillColor;
        OptionalInt pixelColor = raster.getPixel(startX, startY);
        if (pixelColor.isPresent()) {
            this.backgroundColor = pixelColor.getAsInt();
        }
    }

    @Override
    public void fill() {
        seedFill(startX, startY);
    }

    private void seedFill(int x, int y) {
        OptionalInt pixelColor = raster.getPixel(x, y);

        if(pixelColor.isEmpty()){
            return;
        }
        if(pixelColor.getAsInt() != backgroundColor || pixelColor.getAsInt() == fillColor) {
            return;
        }
            raster.setPixel(x, y, fillColor);
            seedFill(x+1, y);
            seedFill(x-1, y);
            seedFill(x, y-1);
            seedFill(x, y+1);
    }
}
