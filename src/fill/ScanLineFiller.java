package fill;

import model.Edge;
import model.Point;
import model.Polygon;
import raster.Raster;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScanLineFiller implements Filler{

    private Polygon polygon;
    private Raster raster;
    private PatternFiller pattern;

    // Конструктор изменен
    public ScanLineFiller(Polygon polygon, Raster raster, PatternFiller pattern) {
        this.polygon = polygon;
        this.raster = raster;
        this.pattern = pattern;
    }

    @Override
    public void fill() {

        if(polygon.getSize() < 3) {
            return;
        }

        ArrayList<Edge> edges = new ArrayList<>();
        int yMin = polygon.getPoint(0).getY();
        int yMax = 0;

        for (int i = 0; i < polygon.getSize(); i++) {
            Point pA = polygon.getPoint(i);
            Point pB = polygon.getPoint((i + 1) % polygon.getSize());

            if (pA.getY() < yMin) yMin = pA.getY();
            if (pA.getY() > yMax) yMax = pA.getY();

            Edge edge = new Edge(pA, pB);
            if (!edge.isHorizontal()) {
                edge.orientate();
                edges.add(edge);
            }
        }

        List<Integer> intersections = new ArrayList<>();
        for (int y = yMin; y <= yMax; y++) {

            intersections.clear();
            for (Edge edge : edges) {
                if (edge.isIntersection(y)) {
                    intersections.add(edge.getIntersection(y));
                }
            }

            Collections.sort(intersections);

            for (int i = 0; i < intersections.size(); i += 2) {
                if (i + 1 < intersections.size()) {
                    int x1 = intersections.get(i);
                    int x2 = intersections.get(i + 1);

                    for (int x = x1; x <= x2; x++) {

                        raster.setPixel(x, y, pattern.getPatternColor(x, y));
                    }
                }
            }
        }
    }
}