package platform.service;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import Model.OnlineEvent;
import Model.VenueEvent;
import platform.repository.OnlineEventRepository;
import platform.repository.VenueEventRepository;

public class EventService {

    private final OnlineEventRepository onlineEventRepository = new OnlineEventRepository();
    private final VenueEventRepository venueEventRepository = new VenueEventRepository();

    public int createOnlineEvent(OnlineEvent event) throws ClassNotFoundException, SQLException {
        return onlineEventRepository.insert(event);
    }

    public int createVenueEvent(VenueEvent event) throws ClassNotFoundException, SQLException {
        return venueEventRepository.insert(event);
    }

    public List<OnlineEvent> listOnlineEvents() throws ClassNotFoundException, SQLException {
        return onlineEventRepository.findAll();
    }

    public List<OnlineEvent> searchOnlineEvents(String term) throws ClassNotFoundException, SQLException {
        return onlineEventRepository.searchByName(term);
    }

    public List<OnlineEvent> listOnlineEventsByDate(Date date) throws ClassNotFoundException, SQLException {
        return onlineEventRepository.findByDate(date);
    }

    public OnlineEvent getOnlineEvent(int id) throws ClassNotFoundException, SQLException {
        return onlineEventRepository.findById(id);
    }

    public List<VenueEvent> listVenueEvents() throws ClassNotFoundException, SQLException {
        return venueEventRepository.findAll();
    }

    public List<VenueEvent> searchVenueEvents(String term) throws ClassNotFoundException, SQLException {
        return venueEventRepository.searchByName(term);
    }

    public List<VenueEvent> listVenueEventsByDate(Date date) throws ClassNotFoundException, SQLException {
        return venueEventRepository.findByDate(date);
    }

    public VenueEvent getVenueEvent(int id) throws ClassNotFoundException, SQLException {
        return venueEventRepository.findById(id);
    }
}
