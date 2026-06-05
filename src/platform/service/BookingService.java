package platform.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import Model.OnlineOrderDetails;
import Model.VenueOrderDetails;
import platform.repository.OnlineOrderRepository;
import platform.repository.VenueOrderRepository;
import platform.util.Db;

public class BookingService {

    private final OnlineOrderRepository onlineOrderRepository = new OnlineOrderRepository();
    private final VenueOrderRepository venueOrderRepository = new VenueOrderRepository();

    public int createPendingOnlineOrder(OnlineOrderDetails order) throws ClassNotFoundException, SQLException {
        return onlineOrderRepository.insert(order);
    }

    public int createPendingVenueOrder(VenueOrderDetails order) throws ClassNotFoundException, SQLException {
        return venueOrderRepository.insert(order);
    }

    public int confirmOnlinePayment(int orderId, int eventId, OnlineOrderDetails paymentDetails) throws ClassNotFoundException, SQLException {
        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);
            try {
                OnlineOrderDetails order = lockOnlineOrder(con, orderId);
                if (order == null) {
                    con.rollback();
                    return 0;
                }

                if (hasText(order.getEventCardNumber())) {
                    con.commit();
                    return 1;
                }

                updateOnlinePayment(con, orderId, paymentDetails);
                int affected = decrementOnlineInventory(con, eventId, order.getQuantity());
                if (affected == 0) {
                    con.rollback();
                    return 0;
                }

                con.commit();
                return 1;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public int confirmVenuePayment(int orderId, int eventId, VenueOrderDetails paymentDetails) throws ClassNotFoundException, SQLException {
        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);
            try {
                VenueOrderDetails order = lockVenueOrder(con, orderId);
                if (order == null) {
                    con.rollback();
                    return 0;
                }

                if (hasText(order.getEventCardNumber())) {
                    con.commit();
                    return 1;
                }

                updateVenuePayment(con, orderId, paymentDetails);
                int affected = decrementVenueInventory(con, eventId, order.getQuantity());
                if (affected == 0) {
                    con.rollback();
                    return 0;
                }

                con.commit();
                return 1;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private OnlineOrderDetails lockOnlineOrder(Connection con, int orderId) throws SQLException {
        String sql = "SELECT * FROM Virtual_Event_platform.OnlineEventTicketBook WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readOnlineOrder(rs);
                }
            }
        }
        return null;
    }

    private VenueOrderDetails lockVenueOrder(Connection con, int orderId) throws SQLException {
        String sql = "SELECT * FROM Virtual_Event_platform.VenueEventTicketBook WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readVenueOrder(rs);
                }
            }
        }
        return null;
    }

    private OnlineOrderDetails readOnlineOrder(ResultSet rs) throws SQLException {
        OnlineOrderDetails ticket = new OnlineOrderDetails();
        ticket.setId(rs.getInt("id"));
        ticket.setQuantity(rs.getInt("quantity"));
        ticket.setEventCardNumber(rs.getString("card_number"));
        return ticket;
    }

    private VenueOrderDetails readVenueOrder(ResultSet rs) throws SQLException {
        VenueOrderDetails ticket = new VenueOrderDetails();
        ticket.setId(rs.getInt("id"));
        ticket.setQuantity(rs.getInt("quantity"));
        ticket.setEventCardNumber(rs.getString("event_card_number"));
        return ticket;
    }

    private void updateOnlinePayment(Connection con, int orderId, OnlineOrderDetails paymentDetails) throws SQLException {
        String sql = "UPDATE Virtual_Event_platform.OnlineEventTicketBook SET address = ?, country = ?, state = ?, city = ?, pin_code = ?, card_number = ?, expiry_date = ?, cvv = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, paymentDetails.getAddress());
            ps.setString(2, paymentDetails.getCountry());
            ps.setString(3, paymentDetails.getState());
            ps.setString(4, paymentDetails.getCity());
            ps.setInt(5, paymentDetails.getPinCode());
            ps.setString(6, paymentDetails.getEventCardNumber());
            ps.setDate(7, paymentDetails.getEventExpiryDate());
            ps.setInt(8, paymentDetails.getCvv());
            ps.setInt(9, orderId);
            ps.executeUpdate();
        }
    }

    private void updateVenuePayment(Connection con, int orderId, VenueOrderDetails paymentDetails) throws SQLException {
        String sql = "UPDATE Virtual_Event_platform.VenueEventTicketBook SET address = ?, country = ?, state = ?, city = ?, pin_code = ?, event_card_number = ?, expiry_date = ?, cvv = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, paymentDetails.getAddress());
            ps.setString(2, paymentDetails.getCountry());
            ps.setString(3, paymentDetails.getState());
            ps.setString(4, paymentDetails.getCity());
            ps.setInt(5, paymentDetails.getPinCode());
            ps.setString(6, paymentDetails.getEventCardNumber());
            ps.setDate(7, paymentDetails.getEventExpiryDate());
            ps.setInt(8, paymentDetails.getCvv());
            ps.setInt(9, orderId);
            ps.executeUpdate();
        }
    }

    private int decrementOnlineInventory(Connection con, int eventId, int quantity) throws SQLException {
        String sql = "UPDATE Virtual_Event_platform.Online_Event SET event_total_tickets = event_total_tickets - ? WHERE id = ? AND event_total_tickets >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, eventId);
            ps.setInt(3, quantity);
            return ps.executeUpdate();
        }
    }

    private int decrementVenueInventory(Connection con, int eventId, int quantity) throws SQLException {
        String sql = "UPDATE Virtual_Event_platform.Venue_Event_ticket SET event_total_tickets = event_total_tickets - ? WHERE id = ? AND event_total_tickets >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, eventId);
            ps.setInt(3, quantity);
            return ps.executeUpdate();
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
