import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

// The Ride-Sharing System, Phase 2. All the data is kept in the nine BST indexes of
// Section 2.3. Every index refers to the same objects (no copies).
// This class never prints anything: all input and output is done in Main.
public class RideSharingSystem implements IRideSharingSystem {

    // ----- riders
    private final IBST<Integer, IRider> ridersById;
    private final IBST<String, IBST<Integer, IRider>> ridersByName;     // BST inside a BST
    private final IBST<String, IBST<Integer, IRider>> ridersByHomeCity; // BST inside a BST
    // ----- drivers
    private final IBST<Integer, IDriver> driversById;
    private final IBST<String, IDriver> driversByPlate;
    private final IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;
    // ----- rides
    private IBST<Integer, IRide> ridesById; // not final: the balanced loading may rebuild it
    private final IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private final IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    // The next ride ID. IDs start at 1 and are never reused.
    private int nextRideId;

    // Bonus (Section 6, question 3): when true, the CSV files are loaded so that the
    // ID indexes are balanced. Off by default (Main turns it on with the argument "balanced").
    private boolean balancedLoading = false;

    public RideSharingSystem() {
        ridersById = new BST<Integer, IRider>();
        ridersByName = new BST<String, IBST<Integer, IRider>>();
        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();
        driversById = new BST<Integer, IDriver>();
        driversByPlate = new BST<String, IDriver>();
        driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();
        ridesById = new BST<Integer, IRide>();
        ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
        ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();
        nextRideId = 1;
    }

    public void setBalancedLoading(boolean balanced) {
        balancedLoading = balanced;
    }

    // =====================================================================
    // Helpers for the non-unique indexes (a BST whose data are inner BSTs keyed by ID)
    // =====================================================================

    // Adds obj (with its id) under key: into the existing inner BST, or into a new one. O(h_out + h_in)
    private static <K extends Comparable<K>, T> void addToGroup(IBST<K, IBST<Integer, T>> index,
                                                                 K key, int id, T obj) {
        if (index.findKey(key)) {
            index.retrieve().insert(id, obj);
        } else {
            IBST<Integer, T> inner = new BST<Integer, T>();
            inner.insert(id, obj);
            index.insert(key, inner);
        }
    }

    // Removes id from the inner BST of key; if the inner BST becomes empty, the key is removed too.
    private static <K extends Comparable<K>, T> void removeFromGroup(IBST<K, IBST<Integer, T>> index,
                                                                      K key, int id) {
        if (!index.findKey(key))
            return;
        IBST<Integer, T> inner = index.retrieve();
        inner.removeKey(id);
        if (inner.empty())
            index.removeKey(key);
    }

    // The objects stored under key, sorted by ID (empty list if the key is not there).
    private static <K extends Comparable<K>, T> LinkedList<T> getGroup(IBST<K, IBST<Integer, T>> index, K key) {
        if (key != null && index.findKey(key))
            return index.retrieve().inOrder();
        return new LinkedList<T>();
    }

    // Copies every element of src to the end of dst. dst must only have been built with
    // insert, so its current is on its last element and insert appends.
    private static <T> void appendAll(LinkedList<T> dst, LinkedList<T> src) {
        if (src.empty())
            return;
        src.findFirst();
        while (true) {
            dst.insert(src.retrieve());
            if (src.last())
                break;
            src.findNext();
        }
    }

    // =====================================================================
    // Loading the CSV files
    // =====================================================================

    // Splits a CSV line and trims every field; returns null if the number of fields is wrong
    // or a field is empty.
    private static String[] fields(String line, int expected) {
        String[] f = line.split(",", -1);
        if (f.length != expected)
            return null;
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].trim();
            if (f[i].length() == 0)
                return null;
        }
        return f;
    }

    // Reads a date/time written as MM/DD/YYYY HH:MM. Throws IllegalArgumentException if the
    // text has another format (DateTime itself checks the ranges).
    public static IDateTime parseDateTime(String text) {
        text = text.trim();
        if (text.length() != 16)
            throw new IllegalArgumentException("Date/time must be MM/DD/YYYY HH:MM");
        for (int pos = 0; pos < 16; pos++) {
            char ch = text.charAt(pos);
            boolean ok;
            if (pos == 2 || pos == 5)
                ok = ch == '/';
            else if (pos == 10)
                ok = ch == ' ';
            else if (pos == 13)
                ok = ch == ':';
            else
                ok = ch >= '0' && ch <= '9';
            if (!ok)
                throw new IllegalArgumentException("Date/time must be MM/DD/YYYY HH:MM");
        }
        return new DateTime(Integer.parseInt(text.substring(6, 10)), Integer.parseInt(text.substring(0, 2)),
                Integer.parseInt(text.substring(3, 5)), Integer.parseInt(text.substring(11, 13)),
                Integer.parseInt(text.substring(14, 16)));
    }

    // Line format: id,name,email,phone,homeCity
    public int loadRidersFromCSV(String ridersFilePath) {
        int added = 0;
        // Used only for the balanced loading: the riders sorted by ID (a temporary BST).
        IBST<Integer, IRider> sorted = new BST<Integer, IRider>();
        try (BufferedReader in = new BufferedReader(new FileReader(ridersFilePath))) {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    String[] f = fields(line, 5);
                    if (f == null)
                        continue;
                    IRider r = new Rider(Integer.parseInt(f[0]), f[1], f[2], f[3], f[4]);
                    if (balancedLoading) {
                        if (!ridersById.findKey(r.getId()))
                            sorted.insert(r.getId(), r); // a repeated ID is skipped
                    } else if (addRider(r))
                        added++;
                } catch (RuntimeException e) {
                    // a line that cannot be parsed is skipped
                }
            }
        } catch (IOException e) {
            return -1;
        }
        if (balancedLoading)
            added = addRidersMedianFirst(toArray(sorted.inOrder(), sorted.size()), 0, sorted.size() - 1);
        return added;
    }

    // Bonus: adds a[lo..hi] (sorted by ID) middle first, then each half the same way.
    // The rider-ID index then gets the smallest possible height.
    private int addRidersMedianFirst(Object[] a, int lo, int hi) {
        if (lo > hi)
            return 0;
        int mid = (lo + hi) / 2;
        int n = addRider((IRider) a[mid]) ? 1 : 0;
        return n + addRidersMedianFirst(a, lo, mid - 1) + addRidersMedianFirst(a, mid + 1, hi);
    }

    // Copies a result list into an array (used only by the balanced loading).
    private static <T> Object[] toArray(LinkedList<T> list, int n) {
        Object[] a = new Object[n];
        if (!list.empty()) {
            list.findFirst();
            for (int i = 0; i < n; i++) {
                a[i] = list.retrieve();
                if (!list.last())
                    list.findNext();
            }
        }
        return a;
    }

    // Line format: id,name,phone,plate,vehicleType
    public int loadDriversFromCSV(String driversFilePath) {
        int added = 0;
        IBST<Integer, IDriver> sorted = new BST<Integer, IDriver>(); // only for balanced loading
        try (BufferedReader in = new BufferedReader(new FileReader(driversFilePath))) {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    String[] f = fields(line, 5);
                    if (f == null)
                        continue;
                    IDriver d = new Driver(Integer.parseInt(f[0]), f[1], f[2], f[3], VehicleType.valueOf(f[4]));
                    if (balancedLoading) {
                        if (!driversById.findKey(d.getId()))
                            sorted.insert(d.getId(), d);
                    } else if (addDriver(d))
                        added++;
                } catch (RuntimeException e) {
                    // skipped
                }
            }
        } catch (IOException e) {
            return -1;
        }
        if (balancedLoading)
            added = addDriversMedianFirst(toArray(sorted.inOrder(), sorted.size()), 0, sorted.size() - 1);
        return added;
    }

    // Bonus: same idea as addRidersMedianFirst.
    private int addDriversMedianFirst(Object[] a, int lo, int hi) {
        if (lo > hi)
            return 0;
        int mid = (lo + hi) / 2;
        int n = addDriver((IDriver) a[mid]) ? 1 : 0;
        return n + addDriversMedianFirst(a, lo, mid - 1) + addDriversMedianFirst(a, mid + 1, hi);
    }

    // Line format: TYPE,pickupLocation,pickupDateTime,dropoffDateTime,dropoffLocation,driverId,riderIds
    // (rider IDs separated by ';'). Note: the driver ID comes before the rider IDs in the file.
    public int loadRidesFromCSV(String ridesFilePath) {
        int added = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(ridesFilePath))) {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    String[] f = fields(line, 7);
                    if (f == null)
                        continue;
                    ITimeSlot slot = new TimeSlot(parseDateTime(f[2]), parseDateTime(f[3]));
                    int driverId = Integer.parseInt(f[5]);
                    String[] idText = f[6].split(";", -1);
                    int[] riderIds = new int[idText.length];
                    for (int i = 0; i < idText.length; i++)
                        riderIds[i] = Integer.parseInt(idText[i].trim());

                    int id = -1;
                    if (f[0].equals("PRIVATE") && riderIds.length == 1)
                        id = schedulePrivateRide(f[1], f[4], slot, riderIds[0], driverId);
                    else if (f[0].equals("SHARED"))
                        id = scheduleSharedRide(f[1], f[4], slot, riderIds, driverId);
                    if (id != -1)
                        added++;
                } catch (RuntimeException e) {
                    // skipped
                }
            }
        } catch (IOException e) {
            return -1;
        }
        if (balancedLoading)
            rebuildRideIdIndex();
        return added;
    }

    // Bonus: ride IDs are given 1, 2, 3, ... while scheduling, so they always reach the ride-ID
    // index in increasing order and it becomes a chain. The load order cannot change that, so
    // after loading the index is rebuilt by inserting the rides middle first.
    private void rebuildRideIdIndex() {
        Object[] a = toArray(ridesById.inOrder(), ridesById.size());
        ridesById = new BST<Integer, IRide>();
        insertRidesMedianFirst(a, 0, a.length - 1);
    }

    private void insertRidesMedianFirst(Object[] a, int lo, int hi) {
        if (lo > hi)
            return;
        int mid = (lo + hi) / 2;
        IRide ride = (IRide) a[mid];
        ridesById.insert(ride.getRideId(), ride);
        insertRidesMedianFirst(a, lo, mid - 1);
        insertRidesMedianFirst(a, mid + 1, hi);
    }

    // =====================================================================
    // Riders
    // =====================================================================

    // Uniqueness is checked first, then the rider is inserted into its three indexes.
    public boolean addRider(IRider rider) {
        if (rider == null || ridersById.findKey(rider.getId()))
            return false;
        ridersById.insert(rider.getId(), rider);
        addToGroup(ridersByName, rider.getName(), rider.getId(), rider);
        addToGroup(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }

    public IRider searchRiderById(int riderId) {
        if (ridersById.findKey(riderId))
            return ridersById.retrieve();
        return null;
    }

    public LinkedList<IRider> searchRidersByName(String fullName) {
        return getGroup(ridersByName, fullName);
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return getGroup(ridersByHomeCity, homeCity);
    }

    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }

    // Private rides of the rider are deleted; the rider leaves the shared rides, and a shared
    // ride with no rider left is deleted. Then the rider is removed from the three indexes.
    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);
        if (rider == null)
            return false;

        // Take a copy of the schedule first, because deleting rides changes it.
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (true) {
                IRide ride = rides.retrieve();
                if (ride instanceof ISharedRide) {
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if (shared.isEmpty())
                        deleteRide(ride);
                } else {
                    deleteRide(ride);
                }
                if (rides.last())
                    break;
                rides.findNext();
            }
        }

        ridersById.removeKey(riderId);
        removeFromGroup(ridersByName, rider.getName(), riderId);
        removeFromGroup(ridersByHomeCity, rider.getHomeCity(), riderId);
        return true;
    }

    // =====================================================================
    // Drivers
    // =====================================================================

    // Both the ID and the plate must be new.
    public boolean addDriver(IDriver driver) {
        if (driver == null || driversById.findKey(driver.getId())
                || driversByPlate.findKey(driver.getVehiclePlate()))
            return false;
        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        addToGroup(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }

    public IDriver searchDriverById(int driverId) {
        if (driversById.findKey(driverId))
            return driversById.retrieve();
        return null;
    }

    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return getGroup(driversByVehicleType, vehicleType);
    }

    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    // All the driver's rides are deleted, then the driver is removed from the three indexes.
    public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);
        if (driver == null)
            return false;
        LinkedList<IRide> rides = driver.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (true) {
                deleteRide(rides.retrieve());
                if (rides.last())
                    break;
                rides.findNext();
            }
        }
        driversById.removeKey(driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromGroup(driversByVehicleType, driver.getVehicleType(), driverId);
        return true;
    }

    // =====================================================================
    // Rides
    // =====================================================================

    private static boolean emptyText(String s) {
        return s == null || s.trim().length() == 0;
    }

    // Inserts a new ride into the three ride indexes.
    private void indexRide(IRide ride) {
        ridesById.insert(ride.getRideId(), ride);
        addToGroup(ridesByPickupLocation, ride.getPickupLocation(), ride.getRideId(), ride);
        addToGroup(ridesByPickupTime, ride.getTimeSlot().getStart(), ride.getRideId(), ride);
    }

    // Removes a ride from every index and from the schedules of its driver and riders.
    // Because a schedule never holds two overlapping rides, removeKey(slot) removes exactly this ride.
    private void deleteRide(IRide ride) {
        int id = ride.getRideId();
        ITimeSlot slot = ride.getTimeSlot();
        ridesById.removeKey(id);
        removeFromGroup(ridesByPickupLocation, ride.getPickupLocation(), id);
        removeFromGroup(ridesByPickupTime, slot.getStart(), id);
        ride.getDriver().getSchedule().removeKey(slot);
        if (ride instanceof IPrivateRide) {
            ((IPrivateRide) ride).getRider().getSchedule().removeKey(slot);
        } else {
            LinkedList<IRider> riders = ((ISharedRide) ride).getParticipants();
            if (!riders.empty()) {
                riders.findFirst();
                while (true) {
                    riders.retrieve().getSchedule().removeKey(slot);
                    if (riders.last())
                        break;
                    riders.findNext();
                }
            }
        }
    }

    // The conflict check is one search in each schedule: findKey returns true if a ride overlaps.
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                                   int riderId, int driverId) {
        if (emptyText(pickupLocation) || emptyText(dropoffLocation) || timeSlot == null)
            return -1;
        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);
        if (rider == null || driver == null)
            return -1;
        if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
            return -1;

        IRide ride = new PrivateRide(nextRideId++, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        indexRide(ride);
        rider.getSchedule().insert(timeSlot, ride);
        driver.getSchedule().insert(timeSlot, ride);
        return ride.getRideId();
    }

    // All the checks are done before anything changes, so a failed call leaves the system as it was.
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                                  int[] riderIds, int driverId) {
        if (emptyText(pickupLocation) || emptyText(dropoffLocation) || timeSlot == null
                || riderIds == null || riderIds.length < 2)
            return -1;
        IDriver driver = searchDriverById(driverId);
        if (driver == null || driver.getSchedule().findKey(timeSlot))
            return -1;

        // A temporary BST (only inside this method) finds duplicate IDs and keeps the riders.
        IBST<Integer, IRider> riders = new BST<Integer, IRider>();
        for (int i = 0; i < riderIds.length; i++) {
            IRider rider = searchRiderById(riderIds[i]);
            if (rider == null || rider.getSchedule().findKey(timeSlot))
                return -1;
            if (!riders.insert(riderIds[i], rider))
                return -1; // the same rider appears twice
        }

        SharedRide ride = new SharedRide(nextRideId++, pickupLocation, dropoffLocation, timeSlot, driver);
        LinkedList<IRider> list = riders.inOrder();
        list.findFirst();
        while (true) {
            IRider rider = list.retrieve();
            ride.addParticipant(rider);
            rider.getSchedule().insert(timeSlot, ride);
            if (list.last())
                break;
            list.findNext();
        }
        driver.getSchedule().insert(timeSlot, ride);
        indexRide(ride);
        return ride.getRideId();
    }

    public boolean cancelRide(int rideId) {
        if (!ridesById.findKey(rideId))
            return false;
        deleteRide(ridesById.retrieve());
        return true;
    }

    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        return getGroup(ridesByPickupLocation, pickupLocation);
    }

    // For every rider with this name, all the rides in the rider's schedule are put in a
    // temporary BST keyed by ride ID: this removes duplicates and sorts them by ride ID.
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        IBST<Integer, IRide> found = new BST<Integer, IRide>();
        LinkedList<IRider> riders = searchRidersByName(riderName);
        if (!riders.empty()) {
            riders.findFirst();
            while (true) {
                LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();
                if (!rides.empty()) {
                    rides.findFirst();
                    while (true) {
                        IRide ride = rides.retrieve();
                        found.insert(ride.getRideId(), ride); // false (ignored) if already there
                        if (rides.last())
                            break;
                        rides.findNext();
                    }
                }
                if (riders.last())
                    break;
                riders.findNext();
            }
        }
        return found.inOrder();
    }

    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (ridesById.findKey(rideId) && ridesById.retrieve() instanceof ISharedRide)
            return ((ISharedRide) ridesById.retrieve()).getParticipants();
        return new LinkedList<IRider>();
    }

    // In-order over the pickup-location index (alphabetical); inside each location the inner
    // BST gives the rides by ride ID. No sorting is needed. O(r)
    public LinkedList<IRide> getAllRidesAlphabetically() {
        LinkedList<IRide> result = new LinkedList<IRide>();
        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupLocation.inOrder();
        if (!groups.empty()) {
            groups.findFirst();
            while (true) {
                appendAll(result, groups.retrieve().inOrder());
                if (groups.last())
                    break;
                groups.findNext();
            }
        }
        return result;
    }

    // rangeSearch on the pickup-time index gives the inner BSTs with from <= time <= to,
    // in time order; each inner BST gives its rides by ride ID.
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        LinkedList<IRide> result = new LinkedList<IRide>();
        if (from == null || to == null || from.compareTo(to) > 0)
            return result;
        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupTime.rangeSearch(from, to);
        if (!groups.empty()) {
            groups.findFirst();
            while (true) {
                appendAll(result, groups.retrieve().inOrder());
                if (groups.last())
                    break;
                groups.findNext();
            }
        }
        return result;
    }

    // The drivers of that type whose schedule has no ride overlapping the slot (one findKey each).
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> result = new LinkedList<IDriver>();
        if (timeSlot == null)
            return result;
        LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
        if (!drivers.empty()) {
            drivers.findFirst();
            while (true) {
                IDriver d = drivers.retrieve();
                if (!d.getSchedule().findKey(timeSlot))
                    result.insert(d);
                if (drivers.last())
                    break;
                drivers.findNext();
            }
        }
        return result;
    }

    // =====================================================================
    // Tree statistics
    // =====================================================================

    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    // For a BST inside a BST, the outer BST is measured.
    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:             return ridersById.size();
            case RIDERS_BY_NAME:           return ridersByName.size();
            case RIDERS_BY_HOME_CITY:      return ridersByHomeCity.size();
            case DRIVERS_BY_ID:            return driversById.size();
            case DRIVERS_BY_PLATE:         return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType.size();
            case RIDES_BY_ID:              return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime.size();
            default:                       return 0;
        }
    }

    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:             return ridersById.height();
            case RIDERS_BY_NAME:           return ridersByName.height();
            case RIDERS_BY_HOME_CITY:      return ridersByHomeCity.height();
            case DRIVERS_BY_ID:            return driversById.height();
            case DRIVERS_BY_PLATE:         return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType.height();
            case RIDES_BY_ID:              return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime.height();
            default:                       return 0;
        }
    }
}
