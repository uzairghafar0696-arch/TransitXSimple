package model;

public abstract class User {
    private int userId; private String name, email, password, role, phone;

    public User(int id, String name, String email, String pw, String role, String phone) {
        this.userId = id; this.name = name; this.email = email;
        this.password = pw; this.role = role; this.phone = phone;
    }

    public abstract String getDashboardTitle();

    public int    getUserId()  { return userId; }
    public String getName()    { return name; }
    public String getEmail()   { return email; }
    public String getPassword(){ return password; }
    public String getRole()    { return role; }
    public String getPhone()   { return phone; }

    @Override public String toString() { return role + ": " + name; }
}
