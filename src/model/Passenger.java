package model;

public class Passenger extends User {
    public Passenger(int id, String name, String email, String pw, String role, String phone) {
        super(id, name, email, pw, role, phone);
    }
    @Override public String getDashboardTitle() { return "Passenger — Book Your Trip"; }
}
