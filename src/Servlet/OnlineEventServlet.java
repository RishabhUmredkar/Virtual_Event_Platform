package Servlet;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import Model.OnlineEvent;
import platform.config.AppConfig;
import platform.service.EventService;
import platform.util.FileStorage;
import platform.util.InputParsers;

@WebServlet("/OnlineEventServlet")
@MultipartConfig
public class OnlineEventServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final EventService eventService = new EventService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String eventName = request.getParameter("event_name");
            String[] categories = request.getParameterValues("event_category");
            String eventCategory = categories == null ? null : String.join(", ", categories);
            java.sql.Date eventDate = InputParsers.parseSqlDate(request.getParameter("event_date"), "MM/dd/yyyy");
            java.sql.Time eventTime = InputParsers.parseSqlTime(request.getParameter("event_time"), "HH:mm");
            int eventDuration = Integer.parseInt(request.getParameter("event_duration"));
            String eventDescription = request.getParameter("event_description");
            String eventHosting = request.getParameter("event_type");
            int eventPrice = Integer.parseInt(request.getParameter("event_price"));
            int eventTotalTickets = Integer.parseInt(request.getParameter("event_total_tickets"));

            Part imagePart = request.getPart("event_image");
            Path uploadDir = resolveUploadPath(request, "Online_Event_Image");
            String fileName = FileStorage.saveUploadedImage(imagePart, uploadDir, eventName);

            OnlineEvent event = new OnlineEvent();
            event.setEvent_name(eventName);
            event.setEvent_category(eventCategory);
            event.setEvent_date(eventDate);
            event.setEvent_time(eventTime);
            event.setEvent_duration(eventDuration);
            event.setEvent_image(fileName);
            event.setEvent_description(eventDescription);
            event.setEvent_hosting(eventHosting);
            event.setEvent_price(eventPrice);
            event.setEvent_total_tickets(eventTotalTickets);

            eventService.createOnlineEvent(event);
            response.sendRedirect("my_organisation_dashboard_events.jsp");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("Error.jsp");
        }
    }

    private Path resolveUploadPath(HttpServletRequest request, String folderName) {
        String realPath = request.getServletContext().getRealPath("/" + folderName);
        if (realPath != null) {
            return Paths.get(realPath);
        }
        return Paths.get(AppConfig.uploadRoot(), folderName);
    }
}
