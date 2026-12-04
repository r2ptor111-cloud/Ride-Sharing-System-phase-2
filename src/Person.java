// Common part of riders and drivers. The ID and the name are BST keys,
// so they are final (no setters). Only the phone number can change.
public abstract class Person implements IPerson {
    private final int id;
    private final String name;
    private String phoneNumber;

    // This person's rides (as a rider or as the driver), keyed by time slot.
    private final IBST<ITimeSlot, IRide> schedule;

    protected Person(int id, String name, String phoneNumber) {
        if (name == null || name.trim().length() == 0)
            throw new IllegalArgumentException("The name must not be empty.");
        this.id = id;
        this.name = name;
        checkPhone(phoneNumber);
        this.phoneNumber = phoneNumber;
        schedule = new BST<ITimeSlot, IRide>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // The phone number must be exactly 10 digits.
    public void setPhoneNumber(String phoneNumber) {
        checkPhone(phoneNumber);
        this.phoneNumber = phoneNumber;
    }

    // Throws IllegalArgumentException unless the text is exactly 10 digits.
    private static void checkPhone(String phoneNumber) {
        boolean ok = phoneNumber != null && phoneNumber.length() == 10;
        for (int i = 0; ok && i < phoneNumber.length(); i++) {
            char c = phoneNumber.charAt(i);
            if (c < '0' || c > '9')
                ok = false;
        }
        if (!ok)
            throw new IllegalArgumentException(
                    "Invalid phone number (must be exactly 10 digits): " + phoneNumber);
    }

    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    public abstract String toString();
}
