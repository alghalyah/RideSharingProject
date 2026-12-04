/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.project;

public class PrivateRide extends Ride implements IPrivateRide {

    private final IRider rider;

    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        if (rider == null) {
            throw new IllegalArgumentException("Rider required");
        }
        this.rider = rider;
    }

    public IRider getRider() {
        return rider;
    }

    public boolean hasRider(int riderId) {
        return rider.getId() == riderId;
    }

    public String toString() {
        return "Private " + super.toString() + " | Rider: " + rider.getName();
    }
}