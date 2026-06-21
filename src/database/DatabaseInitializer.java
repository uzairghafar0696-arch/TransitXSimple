package database;

import java.sql.*;

public class DatabaseInitializer {
    public static void init() {
        createTables();
        seedUsers();
        seedBuses();
        seedRoutes();
        seedSchedules();
    }

    private static void createTables() {
        exec("CREATE TABLE IF NOT EXISTS users(user_id INT AUTO_INCREMENT PRIMARY KEY,full_name VARCHAR(100),email VARCHAR(100) UNIQUE,password VARCHAR(100),role VARCHAR(20),phone VARCHAR(20))");
        exec("CREATE TABLE IF NOT EXISTS buses(bus_id INT AUTO_INCREMENT PRIMARY KEY,plate_number VARCHAR(20) UNIQUE,capacity INT,bus_type VARCHAR(20),status VARCHAR(20) DEFAULT 'ACTIVE',driver_name VARCHAR(100))");
        exec("CREATE TABLE IF NOT EXISTS routes(route_id INT AUTO_INCREMENT PRIMARY KEY,source VARCHAR(100),destination VARCHAR(100),distance DOUBLE,fare DOUBLE,estimated_time VARCHAR(50))");
        exec("CREATE TABLE IF NOT EXISTS schedules(schedule_id INT AUTO_INCREMENT PRIMARY KEY,bus_id INT,route_id INT,departure_time DATETIME,arrival_time DATETIME,status VARCHAR(20) DEFAULT 'SCHEDULED',FOREIGN KEY(bus_id) REFERENCES buses(bus_id) ON DELETE CASCADE,FOREIGN KEY(route_id) REFERENCES routes(route_id) ON DELETE CASCADE)");
        exec("CREATE TABLE IF NOT EXISTS tickets(ticket_id INT AUTO_INCREMENT PRIMARY KEY,passenger_id INT,schedule_id INT,ticket_number VARCHAR(20) DEFAULT 'TX-TEMP',seat_number VARCHAR(10),booking_date DATETIME DEFAULT CURRENT_TIMESTAMP,ticket_status VARCHAR(20) DEFAULT 'CONFIRMED',FOREIGN KEY(passenger_id) REFERENCES users(user_id),FOREIGN KEY(schedule_id) REFERENCES schedules(schedule_id) ON DELETE CASCADE)");
    }

    private static void seedUsers() {
        addUser("Admin User",    "admin@transit.com",      "admin123",    "ADMIN",      "0300-1234567");
        addUser("Ahmed Ali",     "dispatch@transit.com",   "dispatch123", "DISPATCHER", "0301-9876543");
        addUser("Sara Khan",     "sara@transit.com",       "sara123",     "PASSENGER",  "0302-1111111");
        addUser("Ali Hassan",    "ali@transit.com",        "ali123",      "PASSENGER",  "0303-2222222");
    }

    private static void addUser(String name, String email, String pw, String role, String phone) {
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("INSERT IGNORE INTO users(full_name,email,password,role,phone) VALUES(?,?,?,?,?)")) {
            p.setString(1,name); p.setString(2,email); p.setString(3,pw); p.setString(4,role); p.setString(5,phone);
            p.executeUpdate();
        } catch (SQLException ignored) {}
    }

    private static void seedBuses() {
        if (count("buses") > 0) return;
        String[][] buses = {
            {"LHR-001","45","AC","Muhammad Tariq"},    {"LHR-002","40","Non-AC","Aamir Khan"},
            {"LHR-003","50","Luxury","Bilal Hassan"},  {"ISB-001","45","AC","Kamran Akbar"},
            {"ISB-002","40","Non-AC","Shahid Mehmood"},{"KHI-001","50","Luxury","Faisal Raza"},
            {"KHI-002","35","Mini","Tariq Jameel"},    {"MUL-001","45","AC","Imran Butt"}
        };
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("INSERT INTO buses(plate_number,capacity,bus_type,status,driver_name) VALUES(?,?,?,'ACTIVE',?)")) {
            for (String[] b : buses) {
                p.setString(1,b[0]); p.setInt(2,Integer.parseInt(b[1])); p.setString(3,b[2]); p.setString(4,b[3]);
                p.executeUpdate();
            }
        } catch (SQLException ignored) {}
    }

    private static void seedRoutes() {
        if (count("routes") > 0) return;
        String[][] routes = {
            {"Lahore","Islamabad","375","1200","4 hrs 30 min"},
            {"Lahore","Karachi","1210","3500","18 hours"},
            {"Lahore","Multan","348","900","4 hours"},
            {"Islamabad","Peshawar","170","700","2 hrs 30 min"},
            {"Karachi","Hyderabad","165","500","2 hours"},
            {"Lahore","Faisalabad","128","400","1 hr 30 min"}
        };
        try (Connection c = DBConnection.get();
             PreparedStatement p = c.prepareStatement("INSERT INTO routes(source,destination,distance,fare,estimated_time) VALUES(?,?,?,?,?)")) {
            for (String[] r : routes) {
                p.setString(1,r[0]); p.setString(2,r[1]);
                p.setDouble(3,Double.parseDouble(r[2])); p.setDouble(4,Double.parseDouble(r[3])); p.setString(5,r[4]);
                p.executeUpdate();
            }
        } catch (SQLException ignored) {}
    }

    private static void seedSchedules() {
        if (count("schedules") > 0) return;
        String sql = "INSERT INTO schedules(bus_id,route_id,departure_time,arrival_time,status)" +
            " SELECT b.bus_id,r.route_id,DATE_ADD(DATE(NOW()),INTERVAL ? DAY)+INTERVAL ? HOUR," +
            " DATE_ADD(DATE(NOW()),INTERVAL ? DAY)+INTERVAL ? HOUR,'SCHEDULED'" +
            " FROM buses b,routes r WHERE b.plate_number=? AND r.source=? AND r.destination=? LIMIT 1";
        Object[][] sc = {
            {"LHR-001","Lahore","Islamabad",1,8,1,13}, {"LHR-002","Lahore","Islamabad",1,14,1,19},
            {"LHR-003","Lahore","Karachi",1,18,2,12}, {"ISB-001","Lahore","Islamabad",2,7,2,12},
            {"LHR-002","Lahore","Multan",1,7,1,11},   {"ISB-002","Islamabad","Peshawar",1,9,1,12},
            {"KHI-001","Karachi","Hyderabad",1,8,1,10},{"KHI-002","Karachi","Hyderabad",2,14,2,16},
            {"MUL-001","Lahore","Multan",3,6,3,10},   {"LHR-001","Lahore","Faisalabad",1,10,1,12},
        };
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement(sql)) {
            for (Object[] s : sc) {
                p.setInt(1,(int)s[3]); p.setInt(2,(int)s[4]); p.setInt(3,(int)s[5]); p.setInt(4,(int)s[6]);
                p.setString(5,(String)s[0]); p.setString(6,(String)s[1]); p.setString(7,(String)s[2]);
                p.executeUpdate();
            }
        } catch (SQLException ignored) {}
    }

    private static int count(String t) {
        try (Connection c = DBConnection.get(); PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM "+t); ResultSet rs = p.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return 0; }
    }

    private static void exec(String sql) {
        try (Connection c = DBConnection.get(); Statement s = c.createStatement()) { s.execute(sql); }
        catch (SQLException ignored) {}
    }
}
