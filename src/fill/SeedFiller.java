package fill;

import model.Point;
import raster.Raster;

import java.util.LinkedList; // <-- 1. Импорт для Очереди
import java.util.OptionalInt;
import java.util.Queue; // <-- 2. Импорт для Очереди

public class SeedFiller implements Filler {
    private Raster raster;
    private int backgroundColor;
    private int startX, startY;
    private PatternFiller pattern;

    public SeedFiller(int startX, int startY, Raster raster, PatternFiller pattern) {
        this.startY = startY;
        this.startX = startX;
        this.raster = raster;
        this.pattern = pattern;
        OptionalInt pixelColor = raster.getPixel(startX, startY);
        if (pixelColor.isPresent()) {
            this.backgroundColor = pixelColor.getAsInt();
        }
    }

    @Override
    public void fill() {
        if (!shouldFill(startX, startY)){
            return;
        }

        Queue<Point> queue = new LinkedList<>();

        queue.add(new Point(startX, startY));
        raster.setPixel(startX, startY, pattern.getPatternColor(startX, startY));

        while(!queue.isEmpty()){
            Point current = queue.poll();
            int x = current.getX();
            int y = current.getY();

            if(shouldFill(x + 1, y)){
                raster.setPixel(x + 1, y, pattern.getPatternColor(x + 1, y));
                queue.add(new Point(x + 1, y));
            }
            if(shouldFill(x - 1, y)){
                raster.setPixel(x - 1, y, pattern.getPatternColor(x - 1, y));
                queue.add(new Point(x - 1, y));
            }
            if(shouldFill(x, y + 1)){
                raster.setPixel(x, y + 1, pattern.getPatternColor(x, y + 1));
                queue.add(new Point(x, y + 1));
            }
            if(shouldFill(x, y - 1)){
                raster.setPixel(x, y - 1, pattern.getPatternColor (x, y - 1));
                queue.add(new Point(x, y - 1));
            }
        }
    }

    private boolean shouldFill(int x, int y) {
        OptionalInt pixelColor = raster.getPixel(x, y);
        if(pixelColor.isEmpty()){
            return false;
        }
        int color = pixelColor.getAsInt();
        return color == backgroundColor;
    }
}