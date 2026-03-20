package model;

public class Vehicle {

    private int    id;
    private String plateNumber;
    private String model;
    private String assignedDriver;
    private String status;

    public Vehicle(int    id,
                   String plateNumber,
                   String model,
                   String assignedDriver,
                   String status) {
        this.id             = id;
        this.plateNumber    = plateNumber;
        this.model          = model;
        this.assignedDriver = assignedDriver;
        this.status         = status;
    }

    public int    getId()             { return id;             }
    public String getPlateNumber()    { return plateNumber;    }
    public String getModel()          { return model;          }
    public String getAssignedDriver() { return assignedDriver; }
    public String getStatus()         { return status;         }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAssignedDriver(String assignedDriver) {
        this.assignedDriver = assignedDriver;
    }
}