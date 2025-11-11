package model;

public class Edge {
    private Point start;
    private Point end;

    public Edge(int x1, int y1, int x2, int y2) {
        this.start = new Point(x1, y1);
        this.end = new Point(x2, y2);
    }

    public Edge(Point start, Point end) {
        this.start = start;
        this.end = end;
    }

    public int getX1() { return start.getX(); }
    public int getY1() { return start.getY(); }
    public int getX2() { return end.getX(); }
    public int getY2() { return end.getY(); }

    public void setStart(Point start) {
        this.start = start;
    }

    public void setEnd(Point end) {
        this.end = end;
    }

    public boolean isHorizontal() {
        if(this.getY1() == this.getY2()){
            return true;
        }
        return false;
    }

    public void orientate(){
        if(this.getY2() < this.getY1()){
            Point temp = this.start;
            this.setStart(end);
            this.setEnd(temp);
        }
    }

    public boolean isIntersection(int y){
        return y >= this.getY1() && y < this.getY2();
    }

    public int getIntersection(int y){
        float dy = getY2() - getY1();
        if (dy == 0) return getX1();
        float dx = getX2() - getX1();
        float k = dx / dy;
        return Math.round(getX1() + k * (y - getY1()));
    }

}
