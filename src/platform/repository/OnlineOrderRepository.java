package platform.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Model.OnlineOrderDetails;
import platform.util.Db;

public class OnlineOrderRepository {

    public int insert(OnlineOrderDetails ticket) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Virtual_Event_platform.OnlineEventTicketBook (first_name, last_name, email, address, country, state, city, pin_code, event_image, event_name, event_category, event_date, event_time, event_duration, event_description, event_host, quantity, price, total) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindOrderCore(ps, ticket);
            int result = ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    ticket.setId(generatedKeys.getInt(1));
                }
            }
            return result;
        }
    }

    public int upsertPaymentDetails(OnlineOrderDetails ticket, int id) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Virtual_Event_platform.OnlineEventTicketBook (address, id, country, state, city, pin_code, card_number, expiry_date, cvv) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE address = VALUES(address), country = VALUES(country), state = VALUES(state), city = VALUES(city), pin_code = VALUES(pin_code), card_number = VALUES(card_number), expiry_date = VALUES(expiry_date), cvv = VALUES(cvv)";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ticket.getAddress());
            ps.setInt(2, id);
            ps.setString(3, ticket.getCountry());
            ps.setString(4, ticket.getState());
            ps.setString(5, ticket.getCity());
            ps.setInt(6, ticket.getPinCode());
            ps.setString(7, ticket.getEventCardNumber());
            ps.setDate(8, ticket.getEventExpiryDate());
            ps.setInt(9, ticket.getCvv());
            return ps.executeUpdate();
        }
    }

    public OnlineOrderDetails findById(int orderId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Virtual_Event_platform.OnlineEventTicketBook WHERE id = ?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public List<OnlineOrderDetails> findByEmail(String email) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Virtual_Event_platform.OnlineEventTicketBook WHERE email = ? ORDER BY id DESC";
        List<OnlineOrderDetails> orders = new ArrayList<>();
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(map(rs));
                }
            }
        }
        return orders;
    }

    public List<OnlineOrderDetails> findAll() throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Virtual_Event_platform.OnlineEventTicketBook ORDER BY id DESC";
        List<OnlineOrderDetails> orders = new ArrayList<>();
        try (Connection con = Db.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(map(rs));
            }
        }
        return orders;
    }

    public boolean hasPaymentDetails(int orderId) throws ClassNotFoundException, SQLException {
        OnlineOrderDetails order = findById(orderId);
        return order != null && order.getEventCardNumber() != null && !order.getEventCardNumber().trim().isEmpty();
    }

    private void bindOrderCore(PreparedStatement ps, OnlineOrderDetails ticket) throws SQLException {
        ps.setString(1, ticket.getFirstName());
        ps.setString(2, ticket.getLastName());
        ps.setString(3, ticket.getEmail());
        ps.setString(4, ticket.getAddress());
        ps.setString(5, ticket.getCountry());
        ps.setString(6, ticket.getState());
        ps.setString(7, ticket.getCity());
        ps.setInt(8, ticket.getPinCode());
        ps.setString(9, ticket.getEventImage());
        ps.setString(10, ticket.getEventName());
        ps.setString(11, ticket.getEventCategory());
        ps.setDate(12, ticket.getEventDate());
        ps.setTime(13, ticket.getEventTime());
        ps.setInt(14, ticket.getEventDuration());
        ps.setString(15, ticket.getEventDescription());
        ps.setString(16, ticket.getEventHost());
        ps.setInt(17, ticket.getQuantity());
        ps.setInt(18, ticket.getPrice());
        ps.setInt(19, ticket.getTotal());
    }

    private OnlineOrderDetails map(ResultSet rs) throws SQLException {
        OnlineOrderDetails ticket = new OnlineOrderDetails();
        ticket.setId(rs.getInt("id"));
        ticket.setFirstName(rs.getString("first_name"));
        ticket.setLastName(rs.getString("last_name"));
        ticket.setEmail(rs.getString("email"));
        ticket.setAddress(rs.getString("address"));
        ticket.setCountry(rs.getString("country"));
        ticket.setState(rs.getString("state"));
        ticket.setCity(rs.getString("city"));
        ticket.setPinCode(rs.getInt("pin_code"));
        ticket.setEventImage(rs.getString("event_image"));
        ticket.setEventName(rs.getString("event_name"));
        ticket.setEventCategory(rs.getString("event_category"));
        ticket.setEventDate(rs.getDate("event_date"));
        ticket.setEventTime(rs.getTime("event_time"));
        ticket.setEventDuration(rs.getInt("event_duration"));
        ticket.setEventDescription(rs.getString("event_description"));
        ticket.setEventHost(rs.getString("event_host"));
        ticket.setQuantity(rs.getInt("quantity"));
        ticket.setPrice(rs.getInt("price"));
        ticket.setTotal(rs.getInt("total"));
        ticket.setEventCardNumber(rs.getString("card_number"));
        ticket.setEventExpiryDate(rs.getDate("expiry_date"));
        ticket.setCvv(rs.getInt("cvv"));
        return ticket;
    }
}
