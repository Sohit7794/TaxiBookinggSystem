package controller;

import model.Vehicle;
import model.VehicleDAO;
import java.util.List;

public class VehicleController {

    private final VehicleDAO dao = new VehicleDAO();

    public List<Vehicle> getAllVehicles() {
        return dao.getAllVehicles();
    }

    public int getTotalVehicles() {
        return dao.getTotalVehicles();
    }

    public void addVehicle(String plate,
                           String model,
                           String driver,
                           String status) {
        dao.addVehicle(plate, model, driver, status);
    }

    public void deleteVehicle(int id) {
        dao.deleteVehicle(id);
    }

    public void updateStatus(int id, String status) {
        dao.updateStatus(id, status);
    }
}