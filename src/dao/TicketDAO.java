package dao;

import database.DBConnection;
import exception.DatabaseException;
import exception.ValidationException;
import java.sql.*;
import java.util.*;

public class TicketDAO {

    public List<Object[]> getTrips(String from, String to, String type) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.schedule_id, b.plate_number, b.bus_type, r.source, r.destination, r.fare," +
            " s.departure_time, s.arrival_time, r.estimated_time," +
            " (b.capacity-(SELECT COUNT(*) FROM tickets t WHERE t.schedule_id=s.schedule_id AND t.ticket_status='CONFIRMED')) seats" +
            " FROM schedules s JOIN buses b ON s.bus_id=b.bus_id JOIN routes r ON s.route_id=r.route_id" +
            " WHERE s.departure_time>NOW() AND r.source LIKE ? AND r.destination LIKE ?" +
            " AND (?='ALL' OR b.bus_type=?) ORDER BY s.departure_time LIMIT 40";
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1,"%"+from+"%"); p.setString(2,"%"+to+"%");
            p.setString(3,type); p.setString(4,type);
            ResultSet rs = p.executeQuery();
            while (rs.next()) list.add(new Object[]{
                rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getDouble(6),
                rs.getString(7), rs.getString(8), rs.getString(9),
                Math.max(0, rs.getInt(10))});
        } catch (SQLException e) { throw new DatabaseException("Cannot load trips: " + e.getMessage()); }
        return list;
    }

    public String book(int passengerId, int scheduleId) {
        String chk = "SELECT b.capacity,(SELECT COUNT(*) FROM tickets t WHERE t.schedule_id=? AND t.ticket_status='CONFIRMED') booked" +
            " FROM schedules s JOIN buses b ON s.bus_id=b.bus_id WHERE s.schedule_id=?";
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(chk)) {
            p.setInt(1,scheduleId); p.setInt(2,scheduleId);
            ResultSet rs = p.executeQuery();
            if (!rs.next()) throw new ValidationException("Trip not found.");
            int cap = rs.getInt("capacity"), booked = rs.getInt("booked");
            if (booked >= cap) throw new ValidationException("No seats left on this trip.");
            String seat = "S-" + String.format("%02d", booked+1);
            try (PreparedStatement ip = c.prepareStatement(
                    "INSERT INTO tickets(passenger_id,schedule_id,ticket_number,seat_number,ticket_status) VALUES(?,?,'TX-TEMP',?,'CONFIRMED')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ip.setInt(1,passengerId); ip.setInt(2,scheduleId); ip.setString(3,seat);
                ip.executeUpdate();
                ResultSet k = ip.getGeneratedKeys();
                if (k.next()) {
                    int id = k.getInt(1); String no = "TX-"+String.format("%05d",id);
                    try (PreparedStatement up = c.prepareStatement("UPDATE tickets SET ticket_number=? WHERE ticket_id=?")) {
                        up.setString(1,no); up.setInt(2,id); up.executeUpdate();
                    }
                    return no;
                }
            }
        } catch (ValidationException ve) { throw ve; }
        catch (SQLException e) { throw new DatabaseException("Booking error: " + e.getMessage()); }
        return null;
    }

    public List<Object[]> myTickets(int passengerId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.ticket_id, t.ticket_number, CONCAT(r.source,' to ',r.destination)," +
            " s.departure_time, t.seat_number, t.ticket_status, r.fare" +
            " FROM tickets t JOIN schedules s ON t.schedule_id=s.schedule_id" +
            " JOIN routes r ON s.route_id=r.route_id WHERE t.passenger_id=? ORDER BY t.ticket_id DESC";
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1,passengerId); ResultSet rs = p.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getString(6), "Rs."+String.format("%.0f",rs.getDouble(7))});
        } catch (SQLException e) { throw new DatabaseException("Cannot load bookings."); }
        return list;
    }

    public boolean cancel(int ticketId, int passengerId) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement(
                "UPDATE tickets SET ticket_status='CANCELLED' WHERE ticket_id=? AND passenger_id=? AND ticket_status='CONFIRMED'")) {
            p.setInt(1,ticketId); p.setInt(2,passengerId); return p.executeUpdate()>0;
        } catch (SQLException e) { throw new DatabaseException("Cancel failed."); }
    }

    public List<Object[]> allSchedules() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.schedule_id, b.plate_number, r.source, r.destination, s.departure_time, s.status" +
            " FROM schedules s JOIN buses b ON s.bus_id=b.bus_id JOIN routes r ON s.route_id=r.route_id ORDER BY s.departure_time";
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(sql); ResultSet rs = p.executeQuery()) {
            while (rs.next()) list.add(new Object[]{rs.getInt(1), rs.getString(2),
                rs.getString(3)+" → "+rs.getString(4), rs.getString(5), rs.getString(6)});
        } catch (SQLException e) { throw new DatabaseException("Cannot load schedules."); }
        return list;
    }

    public void addSchedule(int busId, int routeId, String dep, String arr) {
        if (dep.trim().isEmpty() || arr.trim().isEmpty())
            throw new ValidationException("Departure and arrival times are required (format: YYYY-MM-DD HH:MM).");
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement(
                "INSERT INTO schedules(bus_id,route_id,departure_time,arrival_time,status) VALUES(?,?,?,?,'SCHEDULED')")) {
            p.setInt(1,busId); p.setInt(2,routeId); p.setString(3,dep.trim()); p.setString(4,arr.trim());
            p.executeUpdate();
        } catch (SQLException e) { throw new DatabaseException("Add schedule failed: " + e.getMessage()); }
    }

    public void deleteSchedule(int id) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("DELETE FROM schedules WHERE schedule_id=?")) {
            p.setInt(1,id); p.executeUpdate();
        } catch (SQLException e) { throw new DatabaseException("Delete schedule failed."); }
    }
}
