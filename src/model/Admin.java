package model;

public class Admin extends User {
    public Admin(int id, String name, String email, String pw, String role, String phone) {
        super(id, name, email, pw, role, phone);
    }
    @Override public String getDashboardTitle() { return "Admin — User Management"; }
}
