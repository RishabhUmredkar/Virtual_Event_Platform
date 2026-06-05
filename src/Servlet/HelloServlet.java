package Servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import Dao.Online_Event_Ticket_Dao;
import Model.OnlineOrderDetails;
import platform.service.BookingService;
import platform.util.InputParsers;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final BookingService bookingService = new BookingService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HttpSession session = request.getSession(false);
            if (session == null) {
                response.sendRedirect("sign_in.jsp");
                return;
            }

            Integer orderId = (Integer) session.getAttribute("orderId");
            Integer eventId = (Integer) session.getAttribute("eventId");
            if (eventId == null) {
                eventId = (Integer) session.getAttribute("id");
            }
            if (orderId == null || eventId == null) {
                response.sendRedirect("checkout.jsp");
                return;
            }

            OnlineOrderDetails payment = new OnlineOrderDetails();
            payment.setAddress(request.getParameter("address"));
            payment.setCountry(request.getParameter("country"));
            payment.setState(request.getParameter("state"));
            payment.setCity(request.getParameter("city"));
            payment.setPinCode(Integer.parseInt(request.getParameter("pinCode")));
            payment.setEventCardNumber(request.getParameter("card_number"));
            payment.setEventExpiryDate(InputParsers.parseSqlDate(request.getParameter("Expiry_date"), "MM/yy"));
            payment.setCvv(Integer.parseInt(request.getParameter("Cvv")));

            int result = bookingService.confirmOnlinePayment(orderId, eventId, payment);
            if (result > 0) {
                OnlineOrderDetails saved = new Online_Event_Ticket_Dao().getTicketById(orderId);
                if (saved != null) {
                    session.setAttribute("orderId", saved.getId());
                }
                response.sendRedirect("booking_confirmed.jsp");
            } else {
                response.sendRedirect("checkout.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("Error.jsp");
        }
    }
}
