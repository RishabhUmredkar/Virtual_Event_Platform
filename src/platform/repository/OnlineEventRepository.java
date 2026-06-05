package platform.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Model.OnlineEvent;
import platform.util.Db;

public class OnlineEventRepository {

    public List<OnlineEvent> findAll() throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Online_Event ORDER BY event_date ASC";
        List<OnlineEvent> events = new ArrayList<>();
        try (Connection con = Db.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                events.add(map(rs));
            }
        }
        return events;
    }

    public List<OnlineEvent> searchByName(String searchEvent) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Online_Event WHERE event_name LIKE ? ORDER BY event_date ASC";
        List<OnlineEvent> events = new ArrayList<>();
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

    public List<OnlineEvent> findByDate(Date filterDate) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Online_Event WHERE DATE(event_date) = ? ORDER BY event_date ASC";
        List<OnlineEvent> events = new ArrayList<>();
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

    public OnlineEvent findById(int id) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Online_Event WHERE id = ?";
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

    public int insert(OnlineEvent event) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Online_Event(event_name, event_category, event_date, event_time, event_duration, event_image, event_description, event_hosting, event_price, event_total_tickets) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, event.getEvent_name());
            ps.setString(2, event.getEvent_category());
            ps.setDate(3, event.getEvent_date());
            ps.setTime(4, event.getEvent_time());
            ps.setInt(5, event.getEvent_duration());
            ps.setString(6, event.getEvent_image());
            ps.setString(7, event.getEvent_description());
            ps.setString(8, event.getEvent_hosting());
            ps.setInt(9, event.getEvent_price());
            ps.setInt(10, event.getEvent_total_tickets());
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
        String sql = "SELECT event_total_tickets FROM Virtual_Event_platform.Online_Event WHERE id = ?";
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
        String sql = "UPDATE Virtual_Event_platform.Online_Event SET event_total_tickets = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, updatedQuantity);
            ps.setInt(2, eventId);
            return ps.executeUpdate();
        }
    }

    private OnlineEvent map(ResultSet rs) throws SQLException {
        OnlineEvent event = new OnlineEvent();
        event.setId(rs.getInt("id"));
        event.setEvent_name(rs.getString("event_name"));
        event.setEvent_category(rs.getString("event_category"));
        event.setEvent_date(rs.getDate("event_date"));
        event.setEvent_time(rs.getTime("event_time"));
        event.setEvent_duration(rs.getInt("event_duration"));
        event.setEvent_image(rs.getString("event_image"));
        event.setEvent_description(rs.getString("event_description"));
        event.setEvent_hosting(rs.getString("event_hosting"));
        event.setEvent_price(rs.getInt("event_price"));
        event.setEvent_total_tickets(rs.getInt("event_total_tickets"));
        return event;
    }
}
