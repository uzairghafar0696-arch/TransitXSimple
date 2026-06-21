package dao;

import database.DBConnection;
import exception.DatabaseException;
import model.Route;
import java.sql.*;
import java.util.*;

public class RouteDAO {
    public void add(String src, String dst, double dist, double fare, String time) {
        if (src.trim().isEmpty() || dst.trim().isEmpty())
            throw new exception.ValidationException("Source and destination required.");
        if (src.equalsIgnoreCase(dst)) throw new exception.ValidationException("Source and destination cannot be same.");
        if (dist <= 0 || fare <= 0)    throw new exception.ValidationException("Distance and fare must be > 0.");
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("INSERT INTO routes(source,destination,distance,fare,estimated_time) VALUES(?,?,?,?,?)")) {
            p.setString(1,src.trim()); p.setString(2,dst.trim());
            p.setDouble(3,dist); p.setDouble(4,fare); p.setString(5,time.trim());
            p.executeUpdate();
        } catch (SQLException e) { throw new DatabaseException("Add route failed: " + e.getMessage()); }
    }

    public List<Route> getAll() {
        List<Route> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("SELECT * FROM routes ORDER BY route_id");
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) list.add(new Route(rs.getInt("route_id"), rs.getString("source"),
                rs.getString("destination"), rs.getDouble("distance"), rs.getDouble("fare"), rs.getString("estimated_time")));
        } catch (SQLException e) { throw new DatabaseException("Cannot load routes."); }
        return list;
    }

    public void delete(int id) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("DELETE FROM routes WHERE route_id=?")) {
            p.setInt(1,id); p.executeUpdate();
        } catch (SQLException e) { throw new DatabaseException("Delete failed: " + e.getMessage()); }
    }
}
