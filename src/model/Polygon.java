package model;

import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private final List<Point> points;

    public Polygon() {
        this.points = new ArrayList<>();
    }

    public void addPoint(Point point) {
        points.add(point);
    }

    public void addPoint(Point point, int index) {
        points.add(index,point);
    }

    public Point getPoint(int index) {
        return points.get(index);
    }

    public int getSize() {
        return points.size();
    }

    public void clear() {
        points.clear();
    }
    public void removePoint(Point point) {
        points.remove(point);
    }

    public boolean isConvex() {
        int size = this.getSize();

        if (size <= 3) {
            return true;
        }
        double firstSign = 0;

        for (int i = 0; i < size; i++) {
            Point p1 = this.getPoint(i);
            Point p2 = this.getPoint((i + 1) % size);
            Point p3 = this.getPoint((i + 2) % size);

            double crossProduct = (double)(p2.getX() - p1.getX()) * (p3.getY() - p2.getY()) -
                    (double)(p2.getY() - p1.getY()) * (p3.getX() - p2.getX());

            if (crossProduct != 0) {
                if (firstSign == 0) {
                    firstSign = Math.signum(crossProduct);
                } else if (Math.signum(crossProduct) != firstSign) {
                    return false;
                }
            }
        }

        return true;
    }

}
