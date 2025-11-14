package model;

import java.util.List;

public class Rectangle extends Polygon{
    public Rectangle() {
        super();
    }

    public void setFourpoints() {
        if (this.getSize() != 3) {
            return;
        }

        Point p1 = this.getPoint(0);
        Point p2 = this.getPoint(1);
        Point p3_raw = this.getPoint(2);

        double vx = p2.getX() - p1.getX();
        double vy = p2.getY() - p1.getY();

        double ux = p3_raw.getX() - p1.getX();
        double uy = p3_raw.getY() - p1.getY();

        double v_dot_v = (vx * vx) + (vy * vy);

        if (v_dot_v == 0) {
            this.clear();
            return;
        }

        double u_dot_v = (ux * vx) + (uy * vy);
        double t = u_dot_v / v_dot_v;

        int p_adjX = (int) (ux - (t * vx));
        int p_adjY = (int) (uy - (t * vy));


        this.removePoint(p3_raw);

        Point p3_new = new Point(p2.getX() + p_adjX, p2.getY() + p_adjY);
        System.out.println("-----------------");
        System.out.println(p3_new.getX() + " " + p3_new.getY());

        Point p4_new = new Point(p1.getX() + p_adjX, p1.getY() + p_adjY);
        System.out.println(p4_new.getX() + " " + p4_new.getY());

        this.addPoint(p3_new);
        this.addPoint(p4_new);
    }

}
