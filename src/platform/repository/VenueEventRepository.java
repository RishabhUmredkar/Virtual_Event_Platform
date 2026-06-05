package platform.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Model.VenueEvent;
import platform.util.Db;

public class VenueEventRepository {

    public List<VenueEvent> findAll() throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Venue_Event_ticket ORDER BY event_date ASC";
        List<VenueEvent> events = new ArrayList<>();
        try (Connection con = Db.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                events.add(map(rs));
            }
        }
        return events;
    }

    public List<VenueEvent> searchByName(String searchEvent) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Venue_Event_ticket WHERE event_name LIKE ? ORDER BY event_date ASC";
        List<VenueEvent> events = new ArrayList<>();
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + searchEvent + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(map(rs));
                }
            }
        }
        return events;
    }

    public List<VenueEvent> findByDate(Date filterDate) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Venue_Event_ticket WHERE DATE(event_date) = ? ORDER BY event_date ASC";
        List<VenueEvent> events = new ArrayList<>();
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, filterDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(map(rs));
                }
            }
        }
        return events;
    }

    public VenueEvent findById(int id) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Venue_Event_ticket WHERE id = ?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public int insert(VenueEvent event) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Venue_Event_ticket(event_name, event_category, event_date, event_time, event_duration, event_image, event_description, event_venue, event_address1, event_address2, event_country, event_state, event_city, event_pin_code, event_price, event_total_tickets) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, event.getEvent_name());
            ps.setString(2, event.getEvent_category());
            ps.setDate(3, event.getEvent_date());
            ps.setTime(4, event.getEvent_time());
            ps.setInt(5, event.getEvent_duration());
            ps.setString(6, event.getEvent_image());
            ps.setString(7, event.getEvent_description());
            ps.setString(8, event.getEvent_venue());
            ps.setString(9, event.getEvent_address1());
            ps.setString(10, event.getEvent_address2());
            ps.setString(11, event.getEvent_country());
            ps.setString(12, event.getEvent_state());
            ps.setString(13, event.getEvent_city());
            ps.setInt(14, event.getEvent_pin_code());
            ps.setInt(15, event.getEvent_price());
            ps.setInt(16, event.getEvent_total_tickets());
            int rows = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    event.setId(keys.getInt(1));
                }
            }
            return rows;
        }
    }

    public int getCurrentQuantityByEventId(Connection con, int id) throws SQLException {
        String sql = "SELECT event_total_tickets FROM Virtual_Event_platform.Venue_Event_ticket WHERE id = ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("event_total_tickets");
                }
            }
        }
        return 0;
    }

    public int updateQuantityByEventId(Connection con, int eventId, int updatedQuantity) throws SQLException {
        String sql = "UPDATE Virtual_Event_platform.Venue_Event_ticket SET event_total_tickets = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, updatedQuantity);
            ps.setInt(2, eventId);
            return ps.executeUpdate();
        }
    }

    private VenueEvent map(ResultSet rs) throws SQLException {
        VenueEvent event = new VenueEvent();
        event.setId(rs.getInt("id"));
        if (hasColumn(rs, "email")) {
            event.setEmail(rs.getString("email"));
        }
        event.setEvent_name(rs.getString("event_name"));
        event.setEvent_category(rs.getString("event_category"));
        event.setEvent_date(rs.getDate("event_date"));
        event.setEvent_time(rs.getTime("event_time"));
        event.setEvent_duration(rs.getInt("event_duration"));
        event.setEvent_image(rs.getString("event_image"));
        event.setEvent_description(rs.getString("event_description"));
        event.setEvent_venue(rs.getString("event_venue"));
        event.setEvent_address1(rs.getString("event_address1"));
        event.setEvent_address2(rs.getString("event_address2"));
        event.setEvent_country(rs.getString("event_country"));
        event.setEvent_state(rs.getString("event_state"));
        event.setEvent_city(rs.getString("event_city"));
        event.setEvent_pin_code(rs.getInt("event_pin_code"));
        event.setEvent_price(rs.getInt("event_price"));
        event.setEvent_total_tickets(rs.getInt("event_total_tickets"));
        return event;
    }

    private boolean hasColumn(ResultSet rs, String name) {
        try {
            rs.findColumn(name);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}
