package model;

public class Dispatcher extends User {
    public Dispatcher(int id, String name, String email, String pw, String role, String phone) {
        super(id, name, email, pw, role, phone);
    }
    @Override public String getDashboardTitle() { return "Dispatcher — Manage Buses & Routes"; }
}
