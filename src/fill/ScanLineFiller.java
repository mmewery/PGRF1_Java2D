package fill;

import model.Edge;
import model.Point;
import model.Polygon;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import rasterize.PolygonRasterizer;

import java.util.ArrayList;
import java.util.Collections;

public class ScanLineFiller implements Filler{

    private Polygon polygon;
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;

    public ScanLineFiller(Polygon polygon, LineRasterizer lineRasterizer, PolygonRasterizer polygonRasterizer) {
        this.polygon = polygon;
        this.lineRasterizer = lineRasterizer;
        this.polygonRasterizer = polygonRasterizer;
    }

    @Override
    public void fill() {

        if(polygon.getSize() >= 3){
            ArrayList<Edge> edges = new ArrayList<>();
            for (int i = 0; i < polygon.getSize(); i++) {
                int indexA = i;
                int indexB = (i + 1) % polygon.getSize();

                Point pA = polygon.getPoint(indexA);
                Point pB = polygon.getPoint(indexB);

                Edge edge = new Edge(pA, pB);
                if(!edge.isHorizontal()){
                    edge.orientate();
                    edges.add(edge);
                }
            }

            int yMin = polygon.getPoint(0).getY();
            int yMax = 0;

            for(int i = 0; i < polygon.getSize(); i++){
                if(polygon.getPoint(i).getY() < yMin){
                    yMin = polygon.getPoint(i).getY();
                }
                if(polygon.getPoint(i).getY() > yMax){
                    yMax = polygon.getPoint(i).getY();
                }
            }

            ArrayList<Integer> intersections = new ArrayList<>();
            for(int y = yMin; y <= yMax; y++){

                for(Edge edge : edges){
                    if(!edge.isIntersection(y)){
                        continue;
                    }
                    int x = edge.getIntersection(y);
                    intersections.add(x);

                }
            }

            Collections.sort(intersections);

            if(intersections.size() % 2 == 0){

            }

        }

    }
}
