package Dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import Model.OnlineEvent;
import platform.repository.OnlineEventRepository;
import platform.service.EventService;

public class Online_Event_Dao {

    private final EventService eventService = new EventService();
    private final OnlineEventRepository repository = new OnlineEventRepository();

    public List<OnlineEvent> getAllEventData() throws ClassNotFoundException, SQLException {
        return eventService.listOnlineEvents();
    }

    public List<OnlineEvent> searchEventByName(String searchEvent) throws ClassNotFoundException, SQLException {
        return eventService.searchOnlineEvents(searchEvent);
    }

    public List<OnlineEvent> searchUserByEvent(String searchEvent) throws ClassNotFoundException, SQLException {
        return eventService.searchOnlineEvents(searchEvent);
    }

    public List<OnlineEvent> getTodayEventData() throws ClassNotFoundException, SQLException {
        return eventService.listOnlineEventsByDate(new Date(System.currentTimeMillis()));
    }

    public List<OnlineEvent> getAllEventDataByDate(Date filterDate) throws ClassNotFoundException, SQLException {
        return eventService.listOnlineEventsByDate(filterDate);
    }

    public OnlineEvent getOneEvent(int id) throws ClassNotFoundException, SQLException {
        return eventService.getOnlineEvent(id);
    }

    public int getCurrentQuantityByEventId(Connection con, int id) throws SQLException {
        return repository.getCurrentQuantityByEventId(con, id);
    }

    public int updateQuantityByEventId(Connection con, int eventId, int updatedQuantity) throws SQLException {
        return repository.updateQuantityByEventId(con, eventId, updatedQuantity);
    }
}
