package model;

public class Booking {

    private int    bookingId;
    private String customerName;
    private String pickupLocation;
    private String destination;
    private double fare;
    private String driver;
    private String status;

    public Booking(int    bookingId,
                   String customerName,
                   String pickupLocation,
                   String destination,
                   double fare,
                   String driver,
                   String status) {
        this.bookingId      = bookingId;
        this.customerName   = customerName;
        this.pickupLocation = pickupLocation;
        this.destination    = destination;
        this.fare           = fare;
        this.driver         = driver;
        this.status         = status;
    }

    public int    getBookingId()      { return bookingId;      }
    public String getCustomerName()   { return customerName;   }
    public String getPickupLocation() { return pickupLocation; }
    public String getDestination()    { return destination;    }
    public double getFare()           { return fare;           }
    public String getDriver()         { return driver;         }
    public String getStatus()         { return status;         }

    public void setDriver(String driver) {
        this.driver = driver;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}