package ds.project;

public class SharedRide extends Ride implements ISharedRide {

    // Participants stored in a BST keyed by rider ID
    private final IBST<Integer, IRider> participants;

    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // Returns the participants sorted by rider ID
    @Override
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Adds a rider if they are not already participating
    @Override
    public boolean addParticipant(IRider rider) {
        if (rider == null) {
            return false;
        }
        // insert returns false if the rider ID is already in the BST
        return participants.insert(rider.getId(), rider);
    }

    // Removes a rider using their ID
    @Override
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    // Checks if a rider is participating
    @Override
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    // Returns true if the ride has no participants
    @Override
    public boolean isEmpty() {
        return participants.empty();
    }

    @Override
    public String toString() {
        String text = "Shared " + super.toString() + " | Riders: ";
        //lists every riders name in the shared ride
        LinkedList<IRider> riders = getParticipants();
        if (riders.empty()) {
            return text + "no riders";
        }

        riders.findfirst();
        while (!riders.last()) {
            text += riders.retrieve().getName();
            text += ", ";
            riders.findnext();
        }
        text += riders.retrieve().getName();
        // last rider/ only rider
        return text;
    }
}
