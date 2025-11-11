package controller;

import fill.ScanLineFiller;
import fill.SeedFiller;
import model.Line;
import model.Point;
import model.Polygon;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerColorTransition;
import rasterize.LineRasterizerTrivial;
import rasterize.PolygonRasterizer;
import view.Panel;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Controller2D {
    private final Panel panel;

    private LineRasterizer lineRasterizerTrivial;
    private LineRasterizer lineRasterizerColorTransition;
    private LineRasterizer currentLineRasterizer;
    private PolygonRasterizer polygonRasterizer;
    private SeedFiller seedFiller;
    private ScanLineFiller scanLineFiller;

    private List<Line> lines;

    private Polygon polygon;
    private Polygon polygonClipper;

    private Point startPoint;
    private Point endPoint;
    private Point tempPolygonPoint;
    private Point fillerStartPoint;

    private enum ShapeMode {LINE, POLYGON, RECTANGLE}
    private ShapeMode shapeMode = ShapeMode.LINE;

    private enum ColorMode {WHITE, COLOR}
    private ColorMode colorMode = ColorMode.WHITE;

    private enum FillMode {SEEDFILL, SCANLINE}
    private FillMode fillMode = FillMode.SEEDFILL;

    private boolean shiftPressed = false;
    private boolean ctrlPressed = false;

    private int vertexIndex = -1;
    private int lineIndex = -1;
    private boolean editingStart = false;

    public Controller2D(Panel panel) {
        this.panel = panel;

        lineRasterizerTrivial = new LineRasterizerTrivial(panel.getRaster());
        lineRasterizerColorTransition = new LineRasterizerColorTransition(panel.getRaster());
        currentLineRasterizer = lineRasterizerTrivial;

        polygonRasterizer = new PolygonRasterizer(lineRasterizerTrivial);

        lines = new ArrayList<>();
        polygon = new Polygon();

        initListener();
    }

    private void initListener(){
        panel.addMouseListener(new MouseAdapter() {
            //nastaví výchozí bod čáry
            @Override
            public void mousePressed(MouseEvent e) {
                if(SwingUtilities.isLeftMouseButton(e)){
                    if (shapeMode == ShapeMode.LINE){
                        startPoint = new Point(e.getX(), e.getY());}

                    if (shapeMode == ShapeMode.POLYGON){
                        polygon.addPoint(new Point(e.getX(), e.getY()));
                    }

                    if (shapeMode == ShapeMode.RECTANGLE){

                    }
                }

                else if (SwingUtilities.isRightMouseButton(e) && ctrlPressed){
                    for (int i = 0; i < polygon.getSize(); i++) {//editace vrcholu na RMB
                        if (polygon.getPoint(i).distance(e.getX(), e.getY()) <= 15) {
                            vertexIndex = i;
                            break;
                        }
                    }
                    if (vertexIndex == -1) {//editace usecek na RMB
                        Point mouse = new Point(e.getX(), e.getY());
                        for (int i = 0; i < lines.size(); i++) {
                            Line line = lines.get(i);
                            if (mouse.distance(line.getStart().getX(), line.getStart().getY()) <= 15) {
                                lineIndex = i;
                                editingStart = true;
                                break;
                            } else if (mouse.distance(line.getEnd().getX(), line.getEnd().getY()) <= 15) {
                                lineIndex = i;
                                editingStart = false;
                                break;
                            }
                        }
                    }
                }
            }
            //nastaví koncový bod úsečky
            @Override
            public void mouseReleased(MouseEvent e) {
                if(SwingUtilities.isLeftMouseButton(e)){
                    if ((shapeMode == ShapeMode.LINE))  {
                        endPoint = adjustForShift(startPoint, new Point(e.getX(), e.getY()));
                        Line line = new Line(startPoint, endPoint);
                        lines.add(line);
                        startPoint = null;
                    }
                    //nastaví vrchol polygonu
                    if (shapeMode == ShapeMode.POLYGON) {
                        tempPolygonPoint = null;
                        polygon.addPoint(new Point(e.getX(), e.getY()));
                    }

                    if (shapeMode == ShapeMode.RECTANGLE) {}
                }
                else if (SwingUtilities.isRightMouseButton(e)) {
                    vertexIndex = -1;
                    lineIndex = -1;
                    editingStart = false;
                    tempPolygonPoint = null;

                }
                drawScene();
            }
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) && e.getClickCount() == 2) {
                    for (int i = 0; i < polygon.getSize(); i++) {
                        if (polygon.getPoint(i).distance(e.getX(), e.getY()) <= 10) {
                            polygon.removePoint(polygon.getPoint(i));
                            break;
                        }
                    }
                    drawScene();
                }
                if(SwingUtilities.isRightMouseButton(e) &&  !ctrlPressed){
                    fillerStartPoint = new Point(e.getX(), e.getY());
                }
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if(SwingUtilities.isLeftMouseButton(e)){
                    //nastaví dočasný koncový bod úsečky během tažení myší
                    if (shapeMode == ShapeMode.LINE) {
                        endPoint = adjustForShift(startPoint, new Point(e.getX(), e.getY()));
                    }
                    //nastavi dočasny vrchol polygonu během tažení myší
                    if (shapeMode == ShapeMode.POLYGON) {
                        tempPolygonPoint = new Point(e.getX(), e.getY());
                    }

                    if (shapeMode == ShapeMode.RECTANGLE) {

                    }
                }
                else if (SwingUtilities.isRightMouseButton(e) && ctrlPressed) {
                    if(vertexIndex >= 0){
                        tempPolygonPoint = new Point(e.getX(), e.getY());
                    }
                    else if (lineIndex >= 0) {
                        Line line = lines.get(lineIndex);
                        Point newPoint = new Point(e.getX(), e.getY());
                        if (editingStart) {
                            line.setStart(newPoint);
                        } else {
                            line.setEnd(newPoint);
                        }
                    }
                }
                drawScene();
            }
        });
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    //clears on C
                    case KeyEvent.VK_C:
                        panel.getRaster().clear();
                        lines.clear();
                        polygon.clear();
                        startPoint = null;
                        endPoint = null;
                        startPoint = null;
                        fillerStartPoint =  null;
                        drawScene();
                        break;
                    //sets drawing mode to line
                    case KeyEvent.VK_L:
                        shapeMode = ShapeMode.LINE;
                        panel.setShapeModeText(shapeMode.toString());
                        drawScene();
                        break;
                    //sets drawing mode to polygon
                    case KeyEvent.VK_P:
                        shapeMode = ShapeMode.POLYGON;
                        panel.setShapeModeText(shapeMode.toString());
                        drawScene();
                        break;
                    //sets drawing mode to rectangle
                    case KeyEvent.VK_R:
                        shapeMode = ShapeMode.RECTANGLE;
                        panel.setShapeModeText(shapeMode.toString());
                        drawScene();
                        break;
                    //sets color mode to white
                    case KeyEvent.VK_W:
                        colorMode = ColorMode.WHITE;
                        panel.setColorModeText(colorMode.toString());
                        currentLineRasterizer = lineRasterizerTrivial;
                        drawScene();
                        break;
                    //sets color mode to color interpolation
                    case KeyEvent.VK_I:
                        colorMode = ColorMode.COLOR;
                        panel.setColorModeText(colorMode.toString());
                        currentLineRasterizer = lineRasterizerColorTransition;
                        drawScene();
                        break;

                    case KeyEvent.VK_SHIFT:
                        shiftPressed = true;
                        break;

                    case KeyEvent.VK_CONTROL:
                        ctrlPressed = true;
                        break;

                    case KeyEvent.VK_F:
                        if(fillMode == FillMode.SEEDFILL){
                            fillMode = FillMode.SCANLINE;
                            panel.setFillModeText(fillMode.toString());
                        }

                        else{
                            fillMode = FillMode.SEEDFILL;
                            panel.setFillModeText(fillMode.toString());
                        }
                        drawScene();
                        break;
                }
            }
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    shiftPressed = false;
                }
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    ctrlPressed = false;
                }
            }

        });
    }


    private void drawScene(){
        panel.getRaster().clear();

        //vykreslí všechny čáry v seznamu lines
        for (Line line : lines){
            currentLineRasterizer.rasterize(line.getX1(), line.getY1(), line.getX2(), line.getY2());
        }

        //rasterizace polygonu
        polygonRasterizer.rasterize(polygon);

        //rasterizace průžné čáry
        if (startPoint != null && endPoint != null) {
            currentLineRasterizer.rasterize(startPoint, endPoint);
        }

        //rasterizace průžných čár - hran polygonu
        if (tempPolygonPoint != null && polygon != null) {
            if(vertexIndex >= 0){//editace vrcholu
                    polygon.removePoint(polygon.getPoint(vertexIndex));
                    polygon.addPoint(tempPolygonPoint, vertexIndex);
                    polygonRasterizer.rasterize(polygon);
            }
            else{//pridavani vrcholu
                if(polygon.getSize() >= 2){
                    polygon.removePoint(polygon.getPoint(polygon.getSize() - 1));
                    polygon.addPoint(tempPolygonPoint);
                    polygonRasterizer.rasterize(polygon);
                }
                else{
                    currentLineRasterizer.rasterize(polygon.getPoint(0), tempPolygonPoint);
                }
            }
        }

        if(fillerStartPoint != null){
            if(fillMode == FillMode.SEEDFILL){
                seedFiller = new SeedFiller(fillerStartPoint.getX(), fillerStartPoint.getY(), panel.getRaster(), 0x00ff00);
                seedFiller.fill();
            }
            if(fillMode == FillMode.SCANLINE){
                scanLineFiller = new ScanLineFiller(polygon, currentLineRasterizer, polygonRasterizer);
                scanLineFiller.fill();
            }

        }

        panel.repaint();
    }
    //zarovnaní úsečky při stlačění SHIFT
    private Point adjustForShift(Point start, Point end) {
        if (start == null || !shiftPressed) return end;

        int dx = end.getX() - start.getX();
        int dy = end.getY() - start.getY();

        if (dx == 0) return new Point(start.getX(), end.getY());

        float tan = Math.abs((float) dy / dx);

        if (tan < 0.4f) { // ~22°
            // vodorovná
            return new Point(end.getX(), start.getY());
        } else if (tan > 2.4f) { // ~67°
            // svislá
            return new Point(start.getX(), end.getY());
        } else {
            // Úhlopříčná
            int signX;
            if (dx >= 0) signX = 1;
            else signX = -1;

            int signY;
            if (dy >= 0) signY = 1;
            else signY = -1;

            int len = Math.min(Math.abs(dx), Math.abs(dy));
            return new Point(start.getX() + len * signX, start.getY() + len * signY);
        }
    }


}
