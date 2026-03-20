package controller;

import model.Driver;
import model.DriverDAO;
import java.util.List;

public class DriverController {

    private final DriverDAO dao = new DriverDAO();

    public List<Driver> getAllDrivers() {
        return dao.getAllDrivers();
    }

    public int getTotalDrivers() {
        return dao.getTotalDrivers();
    }

    public Driver getDriverByName(String name) {
        return dao.getDriverByName(name);
    }

    public void addDriver(String name,
                          String vehicle,
                          double earnings,
                          int    rides,
                          double rating) {
        dao.addDriver(name, vehicle, earnings, rides, rating);
    }

    public void deleteDriver(String name) {
        dao.deleteDriver(name);
    }

    public void updateStatus(String name, String status) {
        dao.updateStatus(name, status);
    }

    public void updateStats(String name, double fare) {
        dao.updateStats(name, fare);
    }
}