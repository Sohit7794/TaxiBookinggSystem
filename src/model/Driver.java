package model;

public class Driver {

    private int    id;
    private String name;
    private String vehicleNumber;
    private double earnings;
    private int    ridesCompleted;
    private double rating;
    private String status;

    // Full constructor
    public Driver(int    id,
                  String name,
                  String vehicleNumber,
                  double earnings,
                  int    ridesCompleted,
                  double rating,
                  String status) {
        this.id             = id;
        this.name           = name;
        this.vehicleNumber  = vehicleNumber;
        this.earnings       = earnings;
        this.ridesCompleted = ridesCompleted;
        this.rating         = rating;
        this.status         = status;
    }

    // Backward-compatible constructor (no id, no status)
    public Driver(String name,
                  String vehicleNumber,
                  double earnings,
                  int    ridesCompleted,
                  double rating) {
        this(0, name, vehicleNumber,
             earnings, ridesCompleted,
             rating, "Online");
    }

    public int    getId()             { return id;             }
    public String getName()           { return name;           }
    public String getVehicleNumber()  { return vehicleNumber;  }
    public double getEarnings()       { return earnings;       }
    public int    getRidesCompleted() { return ridesCompleted; }
    public double getRating()         { return rating;         }
    public String getStatus()         { return status;         }

    public void setStatus(String status)         { this.status         = status;  }
    public void setEarnings(double earnings)     { this.earnings       = earnings;}
    public void setRidesCompleted(int rides)     { this.ridesCompleted = rides;   }
    public void setRating(double rating)         { this.rating         = rating;  }
}