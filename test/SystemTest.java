import java.util.*;

// Self-check for the Phase 2 code (not part of the submission: it uses java.util for a
// brute-force reference). It runs random operations on RideSharingSystem and on a simple
// reference model, and compares every query result. Run: java -cp out:test-out SystemTest
public class SystemTest {
    static int fails = 0;

    static void check(boolean cond, String msg) {
        if (!cond) {
            fails++;
            if (fails < 15) System.out.println("FAIL: " + msg);
        }
    }

    static <T> ArrayList<T> list(LinkedList<T> l) {
        ArrayList<T> a = new ArrayList<>();
        if (l.empty()) return a;
        l.findFirst();
        while (true) { a.add(l.retrieve()); if (l.last()) break; l.findNext(); }
        return a;
    }

    // ---------------------------------------------------------------- reference model
    static class RRide { int id; String pick; int s, e; int driver; TreeSet<Integer> riders = new TreeSet<>(); boolean shared; }
    static TreeMap<Integer, String[]> refRiders = new TreeMap<>();   // id -> {name, city}
    static TreeMap<Integer, Object[]> refDrivers = new TreeMap<>();  // id -> {plate, type}
    static TreeMap<Integer, RRide> refRides = new TreeMap<>();
    static int refNext = 1;

    static boolean overlap(int s1, int e1, int s2, int e2) { return s1 < e2 && s2 < e1; }
    static boolean busy(int person, boolean isDriver, int s, int e) {
        for (RRide r : refRides.values())
            if ((isDriver ? r.driver == person : r.riders.contains(person)) && overlap(r.s, r.e, s, e)) return true;
        return false;
    }
    static IDateTime dt(int minutes) { // minutes from 01/01/2026 00:00, all inside one month
        return new DateTime(2026, 1, 1 + minutes / 1440, (minutes / 60) % 24, minutes % 60);
    }

    public static void main(String[] args) {
        // ------------------------------------------------ unit checks on the BST
        BST<Integer, String> t = new BST<>();
        check(t.empty() && t.size() == 0 && t.height() == 0 && t.nbKeyComp(5) == 0, "empty tree");
        int[] keys = {50, 30, 70, 20, 40, 60, 80, 35, 45, 65};
        for (int k : keys) check(t.insert(k, "v" + k), "insert " + k);
        check(!t.insert(40, "dup"), "duplicate insert must fail");
        check(t.size() == 10 && t.height() == 4, "size/height");
        check(list(t.inOrder()).toString().equals("[v20, v30, v35, v40, v45, v50, v60, v65, v70, v80]"), "inOrder");
        check(list(t.rangeSearch(33, 62)).toString().equals("[v35, v40, v45, v50, v60]"), "rangeSearch");
        check(t.nbKeyComp(45) == 4 && t.nbKeyComp(50) == 1 && t.nbKeyComp(46) == 4, "nbKeyComp");
        check(t.removeKey(30) && !t.findKey(30) && t.size() == 9, "remove two-children node");
        check(t.removeKey(50) && t.findKey(45) && t.retrieve().equals("v45"), "remove root");
        check(!t.removeKey(999), "remove missing");

        // ------------------------------------------------ time slots
        ITimeSlot a = new TimeSlot(dt(60), dt(120)), b = new TimeSlot(dt(120), dt(180)), c = new TimeSlot(dt(90), dt(150));
        check(a.compareTo(b) < 0 && b.compareTo(a) > 0, "touching slots are not a conflict");
        check(a.compareTo(c) == 0 && c.compareTo(b) == 0, "overlap gives 0");
        try { new TimeSlot(dt(10), dt(10)); check(false, "empty slot must throw"); } catch (IllegalArgumentException e) { }
        try { new Driver(1, "x", "0500000000", "AB12345", VehicleType.SUV); check(false, "bad plate must throw"); } catch (IllegalArgumentException e) { }
        try { new Rider(1, "x", "e", "05000", "c"); check(false, "bad phone must throw"); } catch (IllegalArgumentException e) { }

        // ------------------------------------------------ random operations vs reference
        Random rnd = new Random(212);
        RideSharingSystem sys = new RideSharingSystem();
        String[] names = {"Ali", "Sara", "Omar", "Lina", "Huda", "Fahad"};
        String[] cities = {"Riyadh", "Jeddah", "Abha", "Dammam"};
        String[] places = {"P1", "P2", "P3", "P4", "P5"};
        VehicleType[] types = VehicleType.values();
        for (int step = 0; step < 20000; step++) {
            int op = rnd.nextInt(10);
            if (op == 0) { // add rider
                int id = 1 + rnd.nextInt(60);
                String n = names[rnd.nextInt(names.length)], ci = cities[rnd.nextInt(cities.length)];
                boolean got = sys.addRider(new Rider(id, n, "e", "0500000000", ci));
                boolean exp = !refRiders.containsKey(id);
                if (exp) refRiders.put(id, new String[]{n, ci});
                check(got == exp, "addRider " + id);
            } else if (op == 1) { // add driver
                int id = 1 + rnd.nextInt(25);
                String plate = "ABC" + (1000 + rnd.nextInt(30));
                VehicleType ty = types[rnd.nextInt(types.length)];
                boolean exp = !refDrivers.containsKey(id);
                for (Object[] d : refDrivers.values()) if (d[0].equals(plate)) exp = false;
                boolean got = sys.addDriver(new Driver(id, "D", "0500000000", plate, ty));
                if (exp) refDrivers.put(id, new Object[]{plate, ty});
                check(got == exp, "addDriver " + id);
            } else if (op <= 4) { // schedule
                int s = rnd.nextInt(2000), e = s + 15 + rnd.nextInt(120);
                ITimeSlot slot = new TimeSlot(dt(s), dt(e));
                int d = 1 + rnd.nextInt(25);
                String p = places[rnd.nextInt(places.length)];
                if (rnd.nextBoolean()) {
                    int r = 1 + rnd.nextInt(60);
                    boolean ok = refRiders.containsKey(r) && refDrivers.containsKey(d) && !busy(r, false, s, e) && !busy(d, true, s, e);
                    int got = sys.schedulePrivateRide(p, "X", slot, r, d);
                    if (ok) { RRide rr = new RRide(); rr.id = refNext++; rr.pick = p; rr.s = s; rr.e = e; rr.driver = d; rr.riders.add(r); refRides.put(rr.id, rr); }
                    check(got == (ok ? refNext - 1 : -1), "private ride " + got);
                } else {
                    int k = 1 + rnd.nextInt(4);
                    int[] ids = new int[k];
                    for (int i = 0; i < k; i++) ids[i] = 1 + rnd.nextInt(60);
                    boolean ok = k >= 2 && refDrivers.containsKey(d) && !busy(d, true, s, e);
                    TreeSet<Integer> set = new TreeSet<>();
                    for (int id : ids) { if (!refRiders.containsKey(id) || busy(id, false, s, e) || !set.add(id)) ok = false; }
                    int got = sys.scheduleSharedRide(p, "X", slot, ids, d);
                    if (ok) { RRide rr = new RRide(); rr.id = refNext++; rr.pick = p; rr.s = s; rr.e = e; rr.driver = d; rr.riders.addAll(set); rr.shared = true; refRides.put(rr.id, rr); }
                    check(got == (ok ? refNext - 1 : -1), "shared ride " + got);
                }
            } else if (op == 5) { // cancel
                int id = 1 + rnd.nextInt(Math.max(1, refNext));
                check(sys.cancelRide(id) == (refRides.remove(id) != null), "cancel " + id);
            } else if (op == 6 && rnd.nextInt(4) == 0) { // remove rider
                int id = 1 + rnd.nextInt(60);
                boolean exp = refRiders.remove(id) != null;
                if (exp) {
                    Iterator<RRide> it = refRides.values().iterator();
                    while (it.hasNext()) { RRide r = it.next(); if (r.riders.remove(id) && (!r.shared || r.riders.isEmpty())) it.remove(); }
                }
                check(sys.removeRider(id) == exp, "removeRider " + id);
            } else if (op == 7 && rnd.nextInt(6) == 0) { // remove driver
                int id = 1 + rnd.nextInt(25);
                boolean exp = refDrivers.remove(id) != null;
                if (exp) refRides.values().removeIf(r -> r.driver == id);
                check(sys.removeDriver(id) == exp, "removeDriver " + id);
            }

            if (step % 50 == 0) verify(sys, rnd);
        }
        verify(sys, rnd);
        System.out.println(fails == 0 ? "ALL CHECKS PASSED (" + refRides.size() + " rides, " + refRiders.size() + " riders at the end)" : fails + " FAILURES");
    }

    static void verify(RideSharingSystem sys, Random rnd) {
        // riders
        ArrayList<Integer> ids = new ArrayList<>();
        for (IRider r : list(sys.getAllRiders())) ids.add(r.getId());
        check(ids.equals(new ArrayList<>(refRiders.keySet())), "getAllRiders");
        for (String n : new String[]{"Ali", "Sara", "Nobody"}) {
            ArrayList<Integer> exp = new ArrayList<>(), got = new ArrayList<>();
            for (Map.Entry<Integer, String[]> e : refRiders.entrySet()) if (e.getValue()[0].equals(n)) exp.add(e.getKey());
            for (IRider r : list(sys.searchRidersByName(n))) got.add(r.getId());
            check(exp.equals(got), "searchRidersByName " + n);
            // rides by rider name
            TreeSet<Integer> er = new TreeSet<>();
            for (RRide r : refRides.values()) for (int x : r.riders) if (exp.contains(x)) er.add(r.id);
            ArrayList<Integer> gr = new ArrayList<>();
            for (IRide r : list(sys.searchRidesByRiderName(n))) gr.add(r.getRideId());
            check(new ArrayList<>(er).equals(gr), "searchRidesByRiderName " + n);
        }
        for (String ci : new String[]{"Riyadh", "Abha"}) {
            ArrayList<Integer> exp = new ArrayList<>(), got = new ArrayList<>();
            for (Map.Entry<Integer, String[]> e : refRiders.entrySet()) if (e.getValue()[1].equals(ci)) exp.add(e.getKey());
            for (IRider r : list(sys.searchRidersByHomeCity(ci))) got.add(r.getId());
            check(exp.equals(got), "searchRidersByHomeCity");
        }
        // drivers
        ArrayList<Integer> dids = new ArrayList<>();
        for (IDriver d : list(sys.getAllDrivers())) dids.add(d.getId());
        check(dids.equals(new ArrayList<>(refDrivers.keySet())), "getAllDrivers");
        // rides: alphabetical, then by id
        ArrayList<RRide> all = new ArrayList<>(refRides.values());
        all.sort((x, y) -> x.pick.equals(y.pick) ? x.id - y.id : x.pick.compareTo(y.pick));
        ArrayList<Integer> exp = new ArrayList<>(), got = new ArrayList<>();
        for (RRide r : all) exp.add(r.id);
        for (IRide r : list(sys.getAllRidesAlphabetically())) got.add(r.getRideId());
        check(exp.equals(got), "getAllRidesAlphabetically");
        // time range
        int lo = rnd.nextInt(2000), hi = lo + rnd.nextInt(600);
        all.sort((x, y) -> x.s == y.s ? x.id - y.id : x.s - y.s);
        exp.clear(); got.clear();
        for (RRide r : all) if (r.s >= lo && r.s <= hi) exp.add(r.id);
        for (IRide r : list(sys.searchRidesByPickupTimeRange(dt(lo), dt(hi)))) got.add(r.getRideId());
        check(exp.equals(got), "searchRidesByPickupTimeRange");
        // participants and schedules
        for (RRide r : refRides.values()) {
            ArrayList<Integer> p = new ArrayList<>();
            for (IRider x : list(sys.getSharedRideParticipants(r.id))) p.add(x.getId());
            check(r.shared ? p.equals(new ArrayList<>(r.riders)) : p.isEmpty(), "participants " + r.id);
        }
        for (int id : refRiders.keySet()) {
            int n = 0;
            for (RRide r : refRides.values()) if (r.riders.contains(id)) n++;
            check(sys.searchRiderById(id).getSchedule().size() == n, "rider schedule size " + id);
        }
        // available drivers
        int s = rnd.nextInt(2000), e = s + 60;
        VehicleType ty = VehicleType.values()[rnd.nextInt(4)];
        exp.clear(); got.clear();
        for (Map.Entry<Integer, Object[]> d : refDrivers.entrySet()) if (d.getValue()[1] == ty && !busy(d.getKey(), true, s, e)) exp.add(d.getKey());
        for (IDriver d : list(sys.findAvailableDrivers(new TimeSlot(dt(s), dt(e)), ty))) got.add(d.getId());
        check(exp.equals(got), "findAvailableDrivers");
        // index sizes
        check(sys.indexSize(IndexName.RIDERS_BY_ID) == refRiders.size(), "size riders");
        check(sys.indexSize(IndexName.RIDES_BY_ID) == refRides.size(), "size rides");
        HashSet<String> picks = new HashSet<>();
        for (RRide r : refRides.values()) picks.add(r.pick);
        check(sys.indexSize(IndexName.RIDES_BY_PICKUP_LOCATION) == picks.size(), "outer keys removed when inner BST empty");
    }
}
