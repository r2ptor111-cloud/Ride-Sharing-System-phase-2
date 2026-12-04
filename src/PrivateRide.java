// A ride with exactly one rider.
public class PrivateRide extends Ride implements IPrivateRide {
    private final IRider rider;

    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
                       ITimeSlot timeSlot, IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        if (rider == null)
            throw new IllegalArgumentException("A private ride needs a rider.");
        this.rider = rider;
    }

    public IRider getRider() {
        return rider;
    }

    public boolean hasRider(int riderId) {
        return rider.getId() == riderId;
    }

    @Override
    public String toString() {
        return "Private ride [" + baseString() + ", Rider: " + rider.getId()
                + " (" + rider.getName() + ")]";
    }
}
