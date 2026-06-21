package model;

public class Route {
    private int id;
    private String src, dst, time;
    private double dist, fare;

    public Route(int id, String src, String dst, double dist, double fare, String time) {
        this.id = id; this.src = src; this.dst = dst;
        this.dist = dist; this.fare = fare; this.time = time;
    }

    public int    getId()   { return id; }
    public String getSrc()  { return src; }
    public String getDst()  { return dst; }
    public double getDist() { return dist; }
    public double getFare() { return fare; }
    public String getTime() { return time; }

    @Override public String toString() { return src + " → " + dst; }
}
