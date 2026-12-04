// A driver. The plate and the vehicle type are BST keys, so they never change.
public class Driver extends Person implements IDriver {
    private final String vehiclePlate;
    private final VehicleType vehicleType;

    public Driver(int id, String name, String phoneNumber, String vehiclePlate,
                  VehicleType vehicleType) {
        super(id, name, phoneNumber);
        if (!validPlate(vehiclePlate))
            throw new IllegalArgumentException(
                    "Invalid vehicle plate (must be 3 uppercase letters + 4 digits): " + vehiclePlate);
        if (vehicleType == null)
            throw new IllegalArgumentException("The vehicle type must not be null.");
        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    // Plate format: 3 capital letters and then 4 digits (like ABC1234).
    private static boolean validPlate(String plate) {
        if (plate == null || plate.length() != 7)
            return false;
        for (int i = 0; i < 7; i++) {
            char c = plate.charAt(i);
            boolean ok = (i < 3) ? (c >= 'A' && c <= 'Z') : (c >= '0' && c <= '9');
            if (!ok)
                return false;
        }
        return true;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // Drivers are compared by ID only.
    public int compareTo(IDriver other) {
        return Integer.compare(getId(), other.getId());
    }

    @Override
    public String toString() {
        return "Driver [ID: " + getId() + ", Name: " + getName() + ", Phone: " + getPhoneNumber()
                + ", Plate: " + vehiclePlate + ", Vehicle type: " + vehicleType + "]";
    }
}
