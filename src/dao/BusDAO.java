package dao;

import database.DBConnection;
import exception.DatabaseException;
import model.Bus;
import java.sql.*;
import java.util.*;

public class BusDAO {
    public void add(String plate, int cap, String type, String driver) {
        if (plate.trim().isEmpty() || driver.trim().isEmpty())
            throw new exception.ValidationException("Plate and driver are required.");
        if (cap <= 0) throw new exception.ValidationException("Capacity must be > 0.");
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("INSERT INTO buses(plate_number,capacity,bus_type,status,driver_name) VALUES(?,?,?,'ACTIVE',?)")) {
            p.setString(1,plate.trim()); p.setInt(2,cap); p.setString(3,type); p.setString(4,driver.trim());
            p.executeUpdate();
        } catch (SQLException e) { throw new DatabaseException("Add bus failed: " + e.getMessage()); }
    }

    public List<Bus> getAll() {
        List<Bus> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("SELECT * FROM buses ORDER BY bus_id");
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) list.add(new Bus(rs.getInt("bus_id"), rs.getString("plate_number"),
                rs.getInt("capacity"), rs.getString("bus_type"), rs.getString("status"), rs.getString("driver_name")));
        } catch (SQLException e) { throw new DatabaseException("Cannot load buses."); }
        return list;
    }

    public void delete(int id) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("DELETE FROM buses WHERE bus_id=?")) {
            p.setInt(1,id); p.executeUpdate();
        } catch (SQLException e) { throw new DatabaseException("Delete failed: " + e.getMessage()); }
    }
}
