// A rider. The email and the home city never change (the home city is a BST key).
public class Rider extends Person implements IRider {
    private final String email;
    private final String homeCity;

    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        if (homeCity == null || homeCity.trim().length() == 0)
            throw new IllegalArgumentException("The home city must not be empty.");
        this.email = email;
        this.homeCity = homeCity;
    }

    public String getEmail() {
        return email;
    }

    public String getHomeCity() {
        return homeCity;
    }

    // Riders are compared by ID only.
    public int compareTo(IRider other) {
        return Integer.compare(getId(), other.getId());
    }

    @Override
    public String toString() {
        return "Rider [ID: " + getId() + ", Name: " + getName() + ", Email: " + email
                + ", Phone: " + getPhoneNumber() + ", Home city: " + homeCity + "]";
    }
}
