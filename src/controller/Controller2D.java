package controller;

import clip.Clipper;
import fill.ScanLineFiller;
import fill.SeedFiller;
import model.Line;
import model.Point;
import model.Polygon;
import model.Rectangle;
import rasterize.*;
import view.Panel;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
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
    private Polygon clippedPolygon;

    private Rectangle rectangle;

    private Point startPoint;
    private Point endPoint;
    private Point tempPolygonPoint;
    private Point fillerStartPoint;
    private List<Point> rectPoints = new ArrayList<>();

    private enum ShapeMode {LINE, POLYGON, RECTANGLE, CLIPPER}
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
        rectangle = new Rectangle();
        polygonClipper = new Polygon();
        clippedPolygon = new Polygon();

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
                    if (shapeMode == ShapeMode.CLIPPER){
                        Point newPoint = new Point(e.getX(), e.getY());

                        polygonClipper.addPoint(newPoint);
                        if (!polygonClipper.isConvex()) {
                            polygonClipper.removePoint(newPoint);
                            drawScene();
                        }
                    }

                    if (shapeMode == ShapeMode.RECTANGLE){
                        if (rectangle.getSize() == 0 || rectangle.getSize() == 4) {
                            rectangle.clear();
                            startPoint = new Point(e.getX(), e.getY());
                            rectangle.addPoint(startPoint);
                            endPoint = null;
                        }

                        else if (rectangle.getSize() == 2) {
                            rectangle.addPoint(new Point(e.getX(), e.getY()));

                            rectangle.setFourpoints();

                            startPoint = null;
                            endPoint = null;
                            drawScene();
                        }
                    }
                }

                else if (SwingUtilities.isRightMouseButton(e) && ctrlPressed){
                    for (int i = 0; i < polygon.getSize(); i++) {//editace vrcholu na RMB
                        if (polygon.getPoint(i).distance(e.getX(), e.getY()) <= 15) {
                            vertexIndex = i;
                            break;
                        }
                    }
                    for (int i = 0; i < rectangle.getSize(); i++) {//editace vrcholu na RMB
                        if (rectangle.getPoint(i).distance(e.getX(), e.getY()) <= 15) {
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
                    }
                    if (shapeMode == ShapeMode.CLIPPER) {
                        tempPolygonPoint = null;
                    }

                    if (shapeMode == ShapeMode.RECTANGLE) {
                        if (startPoint != null && rectangle.getSize() == 1) {
                            Point p2 = adjustForShift(startPoint, new Point(e.getX(), e.getY()));

                            if (p2.getX() != startPoint.getX() || p2.getY() != startPoint.getY()) {
                                rectangle.addPoint(p2);
                            }
                            endPoint = null;
                        }
                    }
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
                if (SwingUtilities.isRightMouseButton(e) && e.getClickCount() == 2 && ctrlPressed) {
                    for (int i = 0; i < polygon.getSize(); i++) {
                        if (polygon.getPoint(i).distance(e.getX(), e.getY()) <= 10) {
                            polygon.removePoint(polygon.getPoint(i));
                            break;
                        }
                    }
                    for (int i = 0; i < polygonClipper.getSize(); i++) {
                        if (polygonClipper.getPoint(i).distance(e.getX(), e.getY()) <= 10) {
                            polygonClipper.removePoint(polygonClipper.getPoint(i));
                            break;
                        }
                    }
                    for (int i = 0; i < rectangle.getSize(); i++) {
                        if (rectangle.getPoint(i).distance(e.getX(), e.getY()) <= 10) {
                            rectangle.removePoint(rectangle.getPoint(i));
                            break;
                        }
                    }
                    drawScene();
                }
                if(SwingUtilities.isRightMouseButton(e) && !ctrlPressed){
                    fillerStartPoint = new Point(e.getX(), e.getY());
                    drawScene();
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
                    if (shapeMode == ShapeMode.CLIPPER) {
                        tempPolygonPoint = new Point(e.getX(), e.getY());
                    }

                    if (shapeMode == ShapeMode.RECTANGLE) {
                        if (startPoint != null && rectangle.getSize() == 1) {
                            endPoint = adjustForShift(startPoint, new Point(e.getX(), e.getY()));
                        }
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
                        polygonClipper.clear(); // (Тоже хорошая идея)
                        clippedPolygon.clear();
                        rectangle.clear();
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
                    //sets drawing mode to polygon clipper
                    case KeyEvent.VK_K:
                        shapeMode = ShapeMode.CLIPPER;
                        panel.setShapeModeText(shapeMode.toString());
                        drawScene();
                        break;
                    //sets color mode to white
                    case KeyEvent.VK_W:
                        colorMode = ColorMode.WHITE;
                        panel.setColorModeText(colorMode.toString());
                        currentLineRasterizer = lineRasterizerTrivial;
                        polygonRasterizer.setLineRasterizer(currentLineRasterizer);
                        drawScene();
                        break;
                    //sets color mode to color interpolation
                    case KeyEvent.VK_I:
                        colorMode = ColorMode.COLOR;
                        panel.setColorModeText(colorMode.toString());
                        currentLineRasterizer = lineRasterizerColorTransition;
                        polygonRasterizer.setLineRasterizer(currentLineRasterizer);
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
                    case KeyEvent.VK_T: // Клавиша "T" для запуска отсечения
                        if (polygon.getSize() > 0 && polygonClipper.getSize() > 0) {

                            // --- 1. Создаем List<Point> вручную (как и раньше) ---
                            List<Point> clipperPointsList = new ArrayList<>();
                            for (int i = 0; i < polygonClipper.getSize(); i++) {
                                clipperPointsList.add(polygonClipper.getPoint(i));
                            }
                            List<Point> polygonPointsList = new ArrayList<>();
                            for (int i = 0; i < polygon.getSize(); i++) {
                                polygonPointsList.add(polygon.getPoint(i));
                            }

                            Clipper clipper = new Clipper();

                            // --- 2. НОВАЯ УМНАЯ ЛОГИКА ---
                            // Пытаемся отсечь в первый раз
                            List<Point> clippedPoints = clipper.clip(clipperPointsList, polygonPointsList);

                            // ПРОВЕРКА: Если ничего не отсеклось,
                            // значит, мы рисовали clipper в "другом" направлении.
                            if (clippedPoints.isEmpty()) {
                                // Переворачиваем список вершин clipper'а
                                Collections.reverse(clipperPointsList);
                                // И пробуем отсечь еще раз
                                clippedPoints = clipper.clip(clipperPointsList, polygonPointsList);
                            }
                            // --- КОНЕЦ НОВОЙ ЛОГИКИ ---

                            // 3. Сохраняем результат (как и раньше)
                            clippedPolygon.clear();
                            for(Point p : clippedPoints) {
                                clippedPolygon.addPoint(p);
                            }

                            drawScene(); // Перерисовываем сцену
                        }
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
        polygonRasterizer.rasterize(rectangle);
        polygonRasterizer.rasterize(polygonClipper);
        polygonRasterizer.rasterize(clippedPolygon);

        //rasterizace průžné čáry
        if (startPoint != null && endPoint != null) {
            currentLineRasterizer.rasterize(startPoint, endPoint);
        }

        if(tempPolygonPoint != null) {
            //rasterizace průžných čár - hran polygonu
            if (shapeMode == ShapeMode.POLYGON && polygon.getSize() > 0) {
                if (vertexIndex >= 0) {//editace vrcholu
                    polygon.removePoint(polygon.getPoint(vertexIndex));
                    polygon.addPoint(tempPolygonPoint, vertexIndex);
                    polygonRasterizer.rasterize(polygon);
                } else {//pridavani vrcholu
                    if (polygon.getSize() >= 2) {
                        polygon.removePoint(polygon.getPoint(polygon.getSize() - 1));
                        polygon.addPoint(tempPolygonPoint);
                        polygonRasterizer.rasterize(polygon);
                    } else {
                        currentLineRasterizer.rasterize(polygon.getPoint(0), tempPolygonPoint);
                        polygon.addPoint(tempPolygonPoint);
                        tempPolygonPoint = null;
                    }
                }
            }
            if (shapeMode == ShapeMode.CLIPPER && polygonClipper.getSize() > 0) {
                if (vertexIndex >= 0) {//editace vrcholu
                    polygonClipper.removePoint(polygonClipper.getPoint(vertexIndex));
                    polygonClipper.addPoint(tempPolygonPoint, vertexIndex);
                    polygonRasterizer.rasterize(polygonClipper);
                } else {//pridavani vrcholu
                    if (polygonClipper.getSize() >= 2) {
                        polygonClipper.removePoint(polygonClipper.getPoint(polygonClipper.getSize() - 1));
                        polygonClipper.addPoint(tempPolygonPoint);
                        polygonRasterizer.rasterize(polygonClipper);
                    } else {
                        currentLineRasterizer.rasterize(polygonClipper.getPoint(0), tempPolygonPoint);
                        polygonClipper.addPoint(tempPolygonPoint);
                        tempPolygonPoint = null;
                    }
                }
            }
            if (shapeMode == ShapeMode.RECTANGLE && rectangle.getSize() > 0) {
                if (vertexIndex >= 0) {//editace vrcholu
                    rectangle.removePoint(rectangle.getPoint(vertexIndex));
                    rectangle.addPoint(tempPolygonPoint, vertexIndex);
                    polygonRasterizer.rasterize(rectangle);
                }
            }
        }

        if (clippedPolygon.getSize() > 0) {
            // 1. Если есть результат отсечения (после нажатия 'T'),
            //    заливаем ТОЛЬКО его сплошным цветом.
            scanLineFiller = new ScanLineFiller(clippedPolygon, lineRasterizerColorTransition, polygonRasterizer);
            scanLineFiller.fill();
        }
        else if (fillerStartPoint != null) {
            // 2. Иначе (если 'T' не нажата) работаем как обычно
            //    (по клику ПКМ и выбору Seed/Scanline).
            if(fillMode == FillMode.SEEDFILL){
                seedFiller = new SeedFiller(fillerStartPoint.getX(), fillerStartPoint.getY(), panel.getRaster(), 0x00ff00);
                seedFiller.fill();
            }
            if(fillMode == FillMode.SCANLINE){
                scanLineFiller = new ScanLineFiller(polygon, currentLineRasterizer, polygonRasterizer);
                scanLineFiller.fill();
                scanLineFiller = new ScanLineFiller(rectangle, currentLineRasterizer, polygonRasterizer);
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
