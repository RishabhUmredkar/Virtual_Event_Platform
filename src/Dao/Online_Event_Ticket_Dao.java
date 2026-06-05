package Dao;

import java.sql.SQLException;
import java.util.List;

import Model.OnlineOrderDetails;
import platform.repository.OnlineOrderRepository;
import platform.service.BookingService;

public class Online_Event_Ticket_Dao {

    private final BookingService bookingService = new BookingService();
    private final OnlineOrderRepository repository = new OnlineOrderRepository();

    public int insert(OnlineOrderDetails ticket) throws ClassNotFoundException, SQLException {
        return bookingService.createPendingOnlineOrder(ticket);
    }

    public int insertnew(OnlineOrderDetails ticket, Integer id) throws ClassNotFoundException, SQLException {
        return repository.upsertPaymentDetails(ticket, id);
    }

    public OnlineOrderDetails getTicketById(int orderId) throws ClassNotFoundException, SQLException {
        return repository.findById(orderId);
    }

    public List<OnlineOrderDetails> getOneUser(String email) throws ClassNotFoundException, SQLException {
        return repository.findByEmail(email);
    }

    public List<OnlineOrderDetails> getAllData() throws ClassNotFoundException, SQLException {
        return repository.findAll();
    }
}
