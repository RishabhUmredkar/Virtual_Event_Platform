package Dao;

import java.sql.SQLException;
import java.util.List;

import Model.VenueOrderDetails;
import platform.repository.VenueOrderRepository;
import platform.service.BookingService;

public class Venue_Event_Ticket_Dao {

    private final BookingService bookingService = new BookingService();
    private final VenueOrderRepository repository = new VenueOrderRepository();

    public int insert(VenueOrderDetails ticket) throws ClassNotFoundException, SQLException {
        return bookingService.createPendingVenueOrder(ticket);
    }

    public int insertnew(VenueOrderDetails ticket, Integer id) throws ClassNotFoundException, SQLException {
        return repository.upsertPaymentDetails(ticket, id);
    }

    public VenueOrderDetails getTicketById(int orderId) throws ClassNotFoundException, SQLException {
        return repository.findById(orderId);
    }

    public List<VenueOrderDetails> getOneUser(String email) throws ClassNotFoundException, SQLException {
        return repository.findByEmail(email);
    }

    public List<VenueOrderDetails> getAllData() throws ClassNotFoundException, SQLException {
        return repository.findAll();
    }
}
