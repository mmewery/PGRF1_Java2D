package rasterize;

import raster.RasterBufferedImage;

import java.awt.*;

public class LineRasterizerColorTransition extends LineRasterizer {

    public LineRasterizerColorTransition(RasterBufferedImage raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;

        Color c1 = Color.RED;
        Color c2 = Color.BLUE;

        float[] colorComponentsC1 = c1.getColorComponents(null);
        float[] colorComponentsC2 = c2.getColorComponents(null);
        float[] newColors = new float[3];


        if (dx == 0) {
            if (y1 > y2) {
                int temp = y1;
                y1 = y2;
                y2 = temp;
            }
            for (int y = y1; y <= y2; y++) {
                float t = (float) (y - y1) /(y2 - y1);

                for (int i = 0; i < 3; i++)
                    newColors[i] = (colorComponentsC1[i] * (1 - t)) + (t * colorComponentsC2[i]);

                Color newColor = new Color(c1.getColorSpace(), newColors, 1);
                raster.setPixel(x1, y, newColor.getRGB());
            }
            return;
        }


        float k = dy / dx;
        float q = y1 - k * x1;


        if (Math.abs(k) > 1) {
            if (y1 > y2) {
                int tempX = x1, tempY = y1;
                x1 = x2; y1 = y2;
                x2 = tempX; y2 = tempY;
            }
            for (int y = y1; y <= y2; y++) {
                int x = Math.round((y - q) / k);
                float t = (float) (y - y1) /(y2 - y1);

                for (int i = 0; i < 3; i++)
                    newColors[i] = (colorComponentsC1[i] * (1 - t)) + (t * colorComponentsC2[i]);

                Color newColor = new Color(c1.getColorSpace(), newColors, 1);
                raster.setPixel(x, y, newColor.getRGB());
            }
        }

        else {
            if (x1 > x2) {
                int tempX = x1, tempY = y1;
                x1 = x2; y1 = y2;
                x2 = tempX; y2 = tempY;
            }
            for (int x = x1; x <= x2; x++) {
                int y = Math.round(k * x + q);
                float t = (float) (x - x1) /(x2 - x1);

                for (int i = 0; i < 3; i++)
                    newColors[i] = (colorComponentsC1[i] * (1 - t)) + (t * colorComponentsC2[i]);

                Color newColor = new Color(c1.getColorSpace(), newColors, 1);
                raster.setPixel(x, y, newColor.getRGB());
            }
        }

    }
}
