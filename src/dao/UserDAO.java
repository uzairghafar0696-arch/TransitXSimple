package dao;

import database.DBConnection;
import exception.DatabaseException;
import exception.ValidationException;
import model.*;

import java.sql.*;
import java.util.*;

public class UserDAO {

    public User login(String email, String pw) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("SELECT * FROM users WHERE email=? AND password=?")) {
            p.setString(1, email); p.setString(2, pw);
            ResultSet rs = p.executeQuery();
            if (!rs.next()) return null;
            int    id    = rs.getInt("user_id");
            String name  = rs.getString("full_name");
            String role  = rs.getString("role");
            String phone = rs.getString("phone");
            if (role.equals("ADMIN"))      return new Admin(id, name, email, pw, role, phone);
            if (role.equals("DISPATCHER")) return new Dispatcher(id, name, email, pw, role, phone);
            return new Passenger(id, name, email, pw, role, phone);
        } catch (SQLException e) {
            throw new DatabaseException("Login error: " + e.getMessage());
        }
    }

    public void register(String name, String email, String pw, String phone, String role) {
        if (name.trim().isEmpty())      throw new ValidationException("Full name is required.");
        if (!email.contains("@"))       throw new ValidationException("Enter a valid email address.");
        if (pw.length() < 6)            throw new ValidationException("Password must be at least 6 characters.");
        if (phone.trim().length() < 10) throw new ValidationException("Enter a valid phone number (10+ digits).");
        if (emailExists(email))         throw new ValidationException("This email is already registered.");
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO users(full_name,email,password,role,phone) VALUES(?,?,?,?,?)")) {
            p.setString(1, name.trim()); p.setString(2, email.trim());
            p.setString(3, pw);         p.setString(4, role); p.setString(5, phone.trim());
            p.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Registration failed: " + e.getMessage());
        }
    }

    private boolean emailExists(String email) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM users WHERE email=?")) {
            p.setString(1, email);
            ResultSet rs = p.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { return false; }
    }

    public List<Object[]> getAllUsers() {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement(
                     "SELECT user_id,full_name,email,role,phone FROM users ORDER BY user_id");
             ResultSet rs = p.executeQuery()) {
            while (rs.next())
                list.add(new Object[]{rs.getInt(1), rs.getString(2),
                                      rs.getString(3), rs.getString(4), rs.getString(5)});
        } catch (SQLException e) {
            throw new DatabaseException("Cannot load users.");
        }
        return list;
    }
}
