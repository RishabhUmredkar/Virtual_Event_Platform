package Dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import Model.VenueEvent;
import platform.repository.VenueEventRepository;
import platform.service.EventService;

public class Venue_Event_Dao {

    private final EventService eventService = new EventService();
    private final VenueEventRepository repository = new VenueEventRepository();

    public Connection getConnect() throws ClassNotFoundException, SQLException {
        return platform.util.Db.getConnection();
    }

    public List<VenueEvent> getAllEventData() throws ClassNotFoundException, SQLException {
        return eventService.listVenueEvents();
    }

    public List<VenueEvent> searchEventByName(String searchEvent) throws ClassNotFoundException, SQLException {
        return eventService.searchVenueEvents(searchEvent);
    }

    public List<VenueEvent> getTodayEventData() throws ClassNotFoundException, SQLException {
        return eventService.listVenueEventsByDate(new Date(System.currentTimeMillis()));
    }

    public List<VenueEvent> getAllEventDataByDate(Date filterDate) throws ClassNotFoundException, SQLException {
        return eventService.listVenueEventsByDate(filterDate);
    }

    public VenueEvent getOneEvent(int eventId) throws ClassNotFoundException, SQLException {
        return eventService.getVenueEvent(eventId);
    }

    public int getCurrentQuantityByEventId(Connection con, int id) throws SQLException {
        return repository.getCurrentQuantityByEventId(con, id);
    }

    public int updateQuantityByEventId(Connection con, int eventId, int updatedQuantity) throws SQLException {
        return repository.updateQuantityByEventId(con, eventId, updatedQuantity);
    }
}
