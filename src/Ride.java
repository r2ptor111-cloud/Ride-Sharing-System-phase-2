
public abstract class Ride implements IRide {
    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;

    protected Ride(int rideId, String pickupLocation, String dropoffLocation,
                   ITimeSlot timeSlot, IDriver driver) {
        if (pickupLocation == null || pickupLocation.trim().length() == 0
                || dropoffLocation == null || dropoffLocation.trim().length() == 0)
            throw new IllegalArgumentException("The locations must not be empty.");
        if (timeSlot == null || driver == null)
            throw new IllegalArgumentException("The time slot and the driver are required.");
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    public int getRideId() {
        return rideId;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    public IDriver getDriver() {
        return driver;
    }

    public abstract boolean hasRider(int riderId);

 
    public int compareTo(IRide other) {
        return Integer.compare(rideId, other.getRideId());
    }

   
    protected String baseString() {
        return "ID: " + rideId + ", From: " + pickupLocation + ", To: " + dropoffLocation
                + ", Time: " + timeSlot.getStart().format() + " - " + timeSlot.getEnd().format()
                + ", Driver: " + driver.getId() + " (" + driver.getName() + ")";
    }
}
