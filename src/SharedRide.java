// A ride with several riders. The participants are kept in a BST keyed by rider ID.
public class SharedRide extends Ride implements ISharedRide {
    private final IBST<Integer, IRider> participants;

    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
                      ITimeSlot timeSlot, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // In-order traversal, so the riders come sorted by ID. O(p)
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // O(h): one BST insert (false if the rider is already there).
    public boolean addParticipant(IRider rider) {
        if (rider == null)
            return false;
        return participants.insert(rider.getId(), rider);
    }

    // O(h)
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    public boolean isEmpty() {
        return participants.empty();
    }

    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    @Override
    public String toString() {
        String ids = "";
        LinkedList<IRider> list = participants.inOrder();
        if (!list.empty()) {
            list.findFirst();
            while (true) {
                ids += list.retrieve().getId();
                if (list.last())
                    break;
                ids += ", ";
                list.findNext();
            }
        }
        return "Shared ride [" + baseString() + ", Riders: " + ids + "]";
    }
}
