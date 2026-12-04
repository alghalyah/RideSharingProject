/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.project;

public abstract class Ride implements IRide {
    private final int rideId;
    private final String pickupLocation, dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;
    protected Ride(int rideId, String pickupLocation, String dropoffLocation,
                   ITimeSlot timeSlot, IDriver driver) {
        if (pickupLocation == null || pickupLocation.isEmpty() || dropoffLocation == null
                || dropoffLocation.isEmpty() || timeSlot == null || driver == null)
            throw new IllegalArgumentException("Invalid ride details");
        this.rideId = rideId; this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation; this.timeSlot = timeSlot; this.driver = driver;
    }
    public int getRideId() { return rideId; }
    public String getPickupLocation() { return pickupLocation; }
    public String getDropoffLocation() { return dropoffLocation; }
    public ITimeSlot getTimeSlot() { return timeSlot; }
    public IDriver getDriver() { return driver; }
    public int compareTo(IRide other) { return Integer.compare(rideId, other.getRideId()); }
    public abstract boolean hasRider(int riderId);
    public String toString() {
        return "Ride #" + rideId + " | " + pickupLocation + " -> " + dropoffLocation
            + " | " + timeSlot.getStart().format() + " - " + timeSlot.getEnd().format()
            + " | Driver: " + driver.getName();
    }
}
