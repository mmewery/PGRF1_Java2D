package view;

import raster.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;

public class Panel extends JPanel {

    private final RasterBufferedImage raster;

    private String shapeModeText = "LINE";
    private String colorModeText = "WHITE";
    private String fillModeText = "SEEDFILL (SOLID)";

    public Panel(int width, int height) {
        setPreferredSize(new Dimension(width, height));

        raster = new RasterBufferedImage(width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(raster.getImage(), 0, 0, null);

        g.drawString("SHAPE MODE: " + shapeModeText, 20, 30);
        g.drawString("COLOR MODE: " + colorModeText, 20, 50);
        g.drawString("FILL MODE: " + fillModeText, 20, 70);
    }

    public RasterBufferedImage getRaster() {
        return raster;
    }

    public void setShapeModeText(String text) {
        this.shapeModeText = text;
    }

    public void setColorModeText(String text) {
        this.colorModeText = text;
    }

    public void setFillModeText(String text) {
        this.fillModeText = text;
    }

}
