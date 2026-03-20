package controller;

import model.Booking;
import model.BookingDAO;
import java.util.List;

public class BookingController {

    private final BookingDAO dao =
        new BookingDAO();

    public List<Booking> getAllBookings() {
        return dao.getAllBookings();
    }

    public void addBooking(
            String customer,
            String pickup,
            String destination,
            double fare) {
        Booking b = new Booking(
            0,
            customer,
            pickup,
            destination,
            fare,
            "",
            "Pending");
        dao.addBooking(b);
    }

    public void assignDriver(
            int id, String driver) {
        dao.assignDriver(id, driver);
    }

    public void cancelBooking(int id) {
        dao.cancelBooking(id);
    }

    public void updateStatus(
            int id, String status) {
        dao.updateStatus(id, status);
    }

    public List<Booking> search(String keyword) {
        return dao.search(keyword);
    }

    public int getTotalBookings() {
        return dao.getTotalBookings();
    }

    public long getPendingBookings() {
        return dao.getPendingBookings();
    }

    public double getTotalRevenue() {
        return dao.getTotalRevenue();
    }
}