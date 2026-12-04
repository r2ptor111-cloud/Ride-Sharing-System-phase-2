import java.util.Scanner;

// The command-line menu. This is the only class that reads input and prints output;
// every option is done by calling RideSharingSystem methods.
public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final RideSharingSystem system = new RideSharingSystem();

    public static void main(String[] args) {
        // Bonus: "java Main balanced" loads the files so that the ID indexes are balanced.
        if (args.length > 0 && args[0].equalsIgnoreCase("balanced")) {
            system.setBalancedLoading(true);
            System.out.println("Balanced loading is on.");
        }
        // Load the three files in this order and print how many records were loaded.
        printLoaded("riders_100.csv", "riders", system.loadRidersFromCSV("riders_100.csv"));
        printLoaded("drivers_30.csv", "drivers", system.loadDriversFromCSV("drivers_30.csv"));
        printLoaded("rides_40.csv", "rides", system.loadRidesFromCSV("rides_40.csv"));

        int choice = -1;
        while (choice != 0) {
            printMenu();
            String line = readLine("Enter your choice: ");
            if (line == null)
                break; // end of input
            try {
                choice = Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice.\n");
                continue;
            }
            try {
                runOption(choice);
            } catch (IllegalArgumentException e) {
                // Wrong number, date, phone, plate, time slot, ...
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void printLoaded(String file, String what, int n) {
        if (n == -1)
            System.out.println("Could not open " + file + ".");
        else
            System.out.println("Loaded " + n + " " + what + " from " + file + ".");
    }

    private static void printMenu() {
        System.out.println("1. List all riders.");
        System.out.println("2. Search for a rider by ID (with the number of key comparisons).");
        System.out.println("3. Search for riders by home city.");
        System.out.println("4. List all rides alphabetically by pickup location.");
        System.out.println("5. Show the schedule of a rider or a driver.");
        System.out.println("6. Show the size and height of the nine indexes.");
        System.out.println("7. Add a rider.");
        System.out.println("8. List the rides whose pickup time falls in a range.");
        System.out.println("9. Find the available drivers of a vehicle type for a time slot.");
        System.out.println("10. Add a ride.");
        System.out.println("11. Cancel a ride.");
        System.out.println("12. Remove a rider.");
        System.out.println("0. Exit the program.");
    }

    private static void runOption(int choice) {
        switch (choice) {
            case 1:
                printList(system.getAllRiders());
                break;
            case 2: {
                int id = readInt("Enter the rider ID: ");
                IRider r = system.searchRiderById(id);
                System.out.println(r == null ? "No rider with ID " + id + "." : r.toString());
                System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
                break;
            }
            case 3:
                printList(system.searchRidersByHomeCity(readLine("Enter the home city: ").trim()));
                break;
            case 4:
                printList(system.getAllRidesAlphabetically());
                break;
            case 5:
                showSchedule();
                break;
            case 6:
                showIndexes();
                break;
            case 7:
                addRider();
                break;
            case 8: {
                IDateTime from = readDateTime("Enter the start (MM/DD/YYYY HH:MM): ");
                IDateTime to = readDateTime("Enter the end (MM/DD/YYYY HH:MM): ");
                printList(system.searchRidesByPickupTimeRange(from, to));
                break;
            }
            case 9: {
                VehicleType type = readVehicleType();
                ITimeSlot slot = readTimeSlot();
                printList(system.findAvailableDrivers(slot, type));
                break;
            }
            case 10:
                addRide();
                break;
            case 11: {
                int id = readInt("Enter the ride ID: ");
                System.out.println(system.cancelRide(id) ? "Ride " + id + " was cancelled."
                        : "No ride with ID " + id + ". Nothing was cancelled.");
                break;
            }
            case 12: {
                int id = readInt("Enter the rider ID: ");
                System.out.println(system.removeRider(id) ? "Rider " + id + " was removed (with their rides)."
                        : "No rider with ID " + id + ". Nothing was removed.");
                break;
            }
            case 0:
                System.out.println("Goodbye.");
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    // Option 5: the rides of the person's schedule BST, in time order.
    private static void showSchedule() {
        String who = readLine("Rider or driver? (R/D): ").trim().toUpperCase();
        IPerson person;
        if (who.startsWith("R"))
            person = system.searchRiderById(readInt("Enter the rider ID: "));
        else if (who.startsWith("D"))
            person = system.searchDriverById(readInt("Enter the driver ID: "));
        else {
            System.out.println("Please answer R or D.");
            return;
        }
        if (person == null)
            System.out.println("Not found.");
        else {
            System.out.println(person);
            printList(person.getSchedule().inOrder());
        }
    }

    // Option 6: size, height and the smallest possible height ceil(log2(n + 1)) of each index.
    private static void showIndexes() {
        System.out.printf("%-26s %6s %8s %12s%n", "Index", "Size", "Height", "Min height");
        IndexName[] all = IndexName.values();
        for (int i = 0; i < all.length; i++) {
            int n = system.indexSize(all[i]);
            System.out.printf("%-26s %6d %8d %12d%n", all[i], n, system.indexHeight(all[i]), minHeight(n));
        }
    }

    // Smallest h with 2^h - 1 >= n, i.e. ceil(log2(n + 1)).
    private static int minHeight(int n) {
        int h = 0;
        while ((1L << h) - 1 < n)
            h++;
        return h;
    }

    private static void addRider() {
        int id = readInt("ID: ");
        String name = readLine("Full name: ").trim();
        String email = readLine("Email: ").trim();
        String phone = readLine("Phone number (10 digits): ").trim();
        String city = readLine("Home city: ").trim();
        boolean ok = system.addRider(new Rider(id, name, email, phone, city));
        System.out.println(ok ? "Rider added." : "Not added: a rider with ID " + id + " already exists.");
    }

    // Option 10: private or shared, then the details.
    private static void addRide() {
        String type = readLine("Private or shared? (P/S): ").trim().toUpperCase();
        if (!type.startsWith("P") && !type.startsWith("S")) {
            System.out.println("Please answer P or S.");
            return;
        }
        String pickup = readLine("Pickup location: ").trim();
        String dropoff = readLine("Drop-off location: ").trim();
        ITimeSlot slot = readTimeSlot();
        int id;
        if (type.startsWith("P")) {
            int riderId = readInt("Rider ID: ");
            int driverId = readInt("Driver ID: ");
            id = system.schedulePrivateRide(pickup, dropoff, slot, riderId, driverId);
        } else {
            int[] riderIds = readIds("Rider IDs (at least two, separated by spaces or commas): ");
            int driverId = readInt("Driver ID: ");
            id = system.scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
        }
        if (id == -1)
            System.out.println("The ride was not added (unknown rider/driver, schedule conflict, "
                    + "or invalid riders).");
        else
            System.out.println("Ride added with ID " + id + ".");
    }

    // ----------------------------------------------------------------- input helpers

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return input.hasNextLine() ? input.nextLine() : null;
    }

    private static int readInt(String prompt) {
        String s = readLine(prompt);
        try {
            return Integer.parseInt(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a whole number.");
        }
    }

    private static int[] readIds(String prompt) {
        String[] parts = readLine(prompt).trim().split("[,;\\s]+");
        int[] ids = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++)
                ids[i] = Integer.parseInt(parts[i]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("The IDs must be whole numbers.");
        }
        return ids;
    }

    private static IDateTime readDateTime(String prompt) {
        return RideSharingSystem.parseDateTime(readLine(prompt));
    }

    private static ITimeSlot readTimeSlot() {
        IDateTime start = readDateTime("Pickup date/time (MM/DD/YYYY HH:MM): ");
        IDateTime end = readDateTime("Drop-off date/time (MM/DD/YYYY HH:MM): ");
        return new TimeSlot(start, end);
    }

    private static VehicleType readVehicleType() {
        String s = readLine("Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ").trim().toUpperCase();
        try {
            return VehicleType.valueOf(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown vehicle type: " + s);
        }
    }

    // Prints a list one element per line, or a message if it is empty.
    private static <T> void printList(LinkedList<T> list) {
        if (list.empty()) {
            System.out.println("No results.");
            return;
        }
        int n = 0;
        list.findFirst();
        while (true) {
            System.out.println(list.retrieve());
            n++;
            if (list.last())
                break;
            list.findNext();
        }
        System.out.println("(" + n + " result" + (n == 1 ? "" : "s") + ")");
    }
}
