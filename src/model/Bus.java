package model;

public class Bus {
    private int id, capacity;
    private String plate, type, status, driver;

    public Bus(int id, String plate, int capacity, String type, String status, String driver) {
        this.id = id; this.plate = plate; this.capacity = capacity;
        this.type = type; this.status = status; this.driver = driver;
    }

    public int    getId()       { return id; }
    public String getPlate()    { return plate; }
    public int    getCapacity() { return capacity; }
    public String getType()     { return type; }
    public String getStatus()   { return status; }
    public String getDriver()   { return driver; }

    @Override public String toString() { return plate + " (" + type + ")"; }
}
