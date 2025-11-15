package clip;

import model.Point;

import java.util.ArrayList;
import java.util.List;

public class Clipper {
    public List<Point> clip(List<Point> clipperPoints, List<Point> pointsToClip) {
        List<Point> pointstoReturn = new ArrayList<>(pointsToClip);

        for (int i = 0; i < clipperPoints.size(); i++) {
            Point c1 = clipperPoints.get(i);
            Point c2 = clipperPoints.get((i + 1) % clipperPoints.size());

            List<Point> inputList = new ArrayList<>(pointstoReturn);
            pointstoReturn.clear();

            if (inputList.isEmpty()) {
                return new ArrayList<>();
            }

            Point p1 = inputList.get(inputList.size() - 1);

            for (Point p2 : inputList) {
                boolean p1_isInside = isInside(p1, c1, c2);
                boolean p2_isInside = isInside(p2, c1, c2);

                if (p1_isInside && p2_isInside) {
                            pointstoReturn.add(p2);
                }

                else if (p1_isInside && !p2_isInside) {
                    pointstoReturn.add(getIntersection(p1, p2, c1, c2));
                }

                else if (!p1_isInside && p2_isInside) {
                    pointstoReturn.add(getIntersection(p1, p2, c1, c2));
                    pointstoReturn.add(p2);
                }
            p1 = p2;
            }
    }

        return pointstoReturn;}

    private boolean isInside(Point p, Point c1, Point c2) {
                double val = (c2.getX() - c1.getX()) * (p.getY() - c1.getY()) -
                        (c2.getY() - c1.getY()) * (p.getX() - c1.getX());

                return val >= 0;
            }

    private Point getIntersection(Point p1, Point p2, Point c1, Point c2) {
                double dx1 = p2.getX() - p1.getX();
                double dy1 = p2.getY() - p1.getY();

                double dx2 = c2.getX() - c1.getX();
                double dy2 = c2.getY() - c1.getY();

                double denom = (dx1 * dy2) - (dy1 * dx2);

                if (denom == 0) {
                    return p1;
                }

                double dx3 = c1.getX() - p1.getX();
                double dy3 = c1.getY() - p1.getY();

                double t = ((dx3 * dy2) - (dy3 * dx2)) / denom;

                int intersectX = (int) Math.round(p1.getX() + (t * dx1));
                int intersectY = (int) Math.round(p1.getY() + (t * dy1));

                return new Point(intersectX, intersectY);
            }
}
