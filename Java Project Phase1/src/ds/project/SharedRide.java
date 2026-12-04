/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Adds a rider if they are not already participating
    public boolean addParticipant(IRider rider) {
        if (rider == null) {
            return false;
        }
        // insert returns false if the rider ID is already in the BST
        return participants.insert(rider.getId(), rider);
    }

    // Removes a rider using their ID
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    // Checks if a rider is participating
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    // Returns true if the ride has no participants
    public boolean isEmpty() {
        return participants.empty();
    }

    public String toString() {
        return "Shared " + super.toString();
    }
}