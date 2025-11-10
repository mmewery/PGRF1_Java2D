package model;

public class Line {
    private Point start;
    private Point end;

    public Line(int x1, int y1, int x2, int y2) {
        this.start = new Point(x1, y1);
        this.end = new Point(x2, y2);
    }

    public Line(Point start, Point end) {
        this.start = start;
        this.end = end;
    }

    public Point getStart() {
        return start;
    }

    public Point getEnd() {
        return end;
    }

    public int getX1() { return start.getX(); }
    public int getY1() { return start.getY(); }
    public int getX2() { return end.getX(); }
    public int getY2() { return end.getY(); }

    public void setStart(Point start) { this.start = start; }
    public void setEnd(Point end) { this.end = end; }
}
