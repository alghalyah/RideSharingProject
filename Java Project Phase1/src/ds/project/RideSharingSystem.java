package ds.project;


public class RideSharingSystem implements IRideSharingSystem {
    // Rider indexes
    private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // Driver indexes
    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;
    
    
    
    private final IBST<Integer, IRide> ridesById = new BST<>();
private final IBST<String, IBST<Integer, IRide>> ridesByPickupLocation = new BST<>();
private final IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime = new BST<>();
private int nextRideId = 1;


    public RideSharingSystem() {
        ridersById = new BST<Integer, IRider>();
        ridersByName = new BST<String, IBST<Integer, IRider>>();
        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();
        driversById = new BST<Integer, IDriver>();
        driversByPlate = new BST<String, IDriver>();
        driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();
    }

    // --------------------------- CSV loading ---------------------------
    @Override
    public int loadRidersFromCSV(String ridersFilePath) {
        int riderCount = 0;
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.FileReader(ridersFilePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String email = parts[2].trim();
                    String phoneNumber = parts[3].trim();
                    String homeCity = parts[4].trim();
                    IRider rider = new Rider(id, name, email, phoneNumber, homeCity);
                    if (addRider(rider)) {
                        riderCount++;
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    // Skip invalid records
                }
            }
            return riderCount;
        } catch (java.io.IOException e) {
            return -1;
        }
    }

    @Override
    public int loadDriversFromCSV(String driversFilePath) {
        int driverCount = 0;
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.FileReader(driversFilePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    int id = Integer.parseInt(parts[0].trim());
                    Driver driver = new Driver(id, parts[1].trim(), parts[2].trim(),
                            parts[3].trim(), VehicleType.valueOf(parts[4].trim()));
                    // Count only drivers successfully added to all three indexes
                    if (addDriver(driver)) {
                        driverCount++;
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    // Skip invalid records
                }
            }
            return driverCount;
        } catch (java.io.IOException e) {
            return -1;
        }
    }

    // ------------------------------ Riders ------------------------------
    @Override
    public boolean addRider(IRider rider) {
        if (rider == null || ridersById.findKey(rider.getId())) {
            return false;
        }
        // Insert the rider into all three rider indexes
        ridersById.insert(rider.getId(), rider);
        addToNestedIndex(ridersByName, rider.getName(), rider.getId(), rider);
        addToNestedIndex(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }

    @Override
    public IRider searchRiderById(int riderId) {
        if (ridersById.findKey(riderId)) {
            return ridersById.retrieve();
        }
        return null;
    }

    @Override
    public LinkedList<IRider> searchRidersByName(String fullName) {
        if (ridersByName.findKey(fullName)) {
            return ridersByName.retrieve().inOrder();
        }
        return new LinkedList<IRider>();
    }

    @Override
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        if (ridersByHomeCity.findKey(homeCity)) {
            return ridersByHomeCity.retrieve().inOrder();
        }
        return new LinkedList<IRider>();
    }

    @Override
    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }

    @Override
    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);
        if (rider == null) {
            return false;
        }
        // Copy the rider's rides before modifying schedules
        LinkedList<IRide> myRides = rider.getSchedule().inOrder();
        if (!myRides.empty()) {
            myRides.findfirst();
            while (true) {
                IRide ride = myRides.retrieve();
                if (ride instanceof IPrivateRide) {
                    if (!cancelRide(ride.getRideId())) {
                        return false;
                    }
                } else if (ride instanceof ISharedRide) {
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if (shared.isEmpty() && !cancelRide(ride.getRideId())) {
                        return false;
                    }
                }
                if (myRides.last()) {
                    break;
                }
                myRides.findnext();
            }
        }
        // Remove the rider from the three rider indexes
        ridersById.removeKey(riderId);
        removeFromNestedIndex(ridersByName, rider.getName(), riderId);
        removeFromNestedIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
        return true;
    }

    // ------------------------------ Drivers -----------------------------
    @Override
    public boolean addDriver(IDriver driver) {
        if (driver == null) {
            return false;
        }
        // First and second BSTs: check for duplicates
        if (driversById.findKey(driver.getId())
                || driversByPlate.findKey(driver.getVehiclePlate())) {
            return false;
        }
        // First BST: insert the driver using ID
        driversById.insert(driver.getId(), driver);
        // Second BST: insert the driver using vehicle plate
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        // Third BST: find or create the inner BST for the vehicle type
        VehicleType type = driver.getVehicleType();
        if (!driversByVehicleType.findKey(type)) {
            driversByVehicleType.insert(type, new BST<Integer, IDriver>());
        }
        driversByVehicleType.findKey(type);
        driversByVehicleType.retrieve().insert(driver.getId(), driver);
        return true;
    }

    @Override
    public IDriver searchDriverById(int driverId) {
        // First BST: search for the driver using ID
        if (driversById.findKey(driverId)) {
            return driversById.retrieve();
        }
        return null;
    }

   
    public IDriver searchDriverByVehiclePlate(String vehiclePlate) {
        // Second BST: search for the driver using vehicle plate
        if (driversByPlate.findKey(vehiclePlate)) {
            return driversByPlate.retrieve();
        }
        return null;
    }

    @Override
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        // Third BST: search for the vehicle type
        if (driversByVehicleType.findKey(vehicleType)) {
            // Return all drivers from the inner BST, sorted by ID
            return driversByVehicleType.retrieve().inOrder();
        }
        return new LinkedList<IDriver>();
    }

    @Override
    public LinkedList<IDriver> getAllDrivers() {
        // First BST: return all drivers sorted by ID
        return driversById.inOrder();
    }

    @Override
    public LinkedList<IDriver> findAvailableDrivers(
            ITimeSlot timeSlot, VehicleType vehicleType) {
        // Get drivers of the requested vehicle type, sorted by ID
        LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
        LinkedList<IDriver> available = new LinkedList<IDriver>();
        if (drivers.empty()) {
            return available;
        }
        drivers.findfirst();
        while (true) {
            IDriver driver = drivers.retrieve();
            // Check for overlapping rides in the driver's schedule
            if (!driver.getSchedule().findKey(timeSlot)) {
                available.insert(driver);
            }
            if (drivers.last()) {
                break;
            }
            drivers.findnext();
        }
        return available;
    }

    @Override
    public boolean removeDriver(int driverId) {
        // Check if the driver exists
        IDriver driver = searchDriverById(driverId);
        if (driver == null) {
            return false;
        }
        // Copy the driver's rides before modifying the schedule
        LinkedList<IRide> allRides = driver.getSchedule().inOrder();
        if (!allRides.empty()) {
            allRides.findfirst();
            while (true) {
                IRide ride = allRides.retrieve();
                // Remove the ride from all indexes and schedules
                if (!cancelRide(ride.getRideId())) {
                    return false;
                }
                if (allRides.last()) {
                    break;
                }
                allRides.findnext();
            }
        }
        // First BST: remove the driver using ID
        driversById.removeKey(driverId);
        // Second BST: remove the driver using vehicle plate
        driversByPlate.removeKey(driver.getVehiclePlate());
        // Third BST: find the vehicle type
        VehicleType type = driver.getVehicleType();
        if (driversByVehicleType.findKey(type)) {
            IBST<Integer, IDriver> inner = driversByVehicleType.retrieve();
            // Remove the driver from the inner BST
            inner.removeKey(driverId);
            // Remove the vehicle type if its inner BST is empty
            if (inner.empty()) {
                driversByVehicleType.removeKey(type);
            }
        }
        return true;
    }

    // ------------------------------- Rides ------------------------------
    
    @Override
    public int loadRidesFromCSV(String ridesFilePath) {
    int loaded = 0;
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(ridesFilePath))) {
        String line;
        while ((line = br.readLine()) != null) {
            try {
                String[] a = line.split(",", -1);
                if (a.length != 7) continue;
                String[] start = a[2].trim().split("[/ :]+");
                String[] end = a[3].trim().split("[/ :]+");
                ITimeSlot slot = new TimeSlot(new DateTime(Integer.parseInt(start[2]), Integer.parseInt(start[0]), Integer.parseInt(start[1]), Integer.parseInt(start[3]), Integer.parseInt(start[4])),
                    new DateTime(Integer.parseInt(end[2]), Integer.parseInt(end[0]), Integer.parseInt(end[1]), Integer.parseInt(end[3]), Integer.parseInt(end[4])));
                int driver = Integer.parseInt(a[5].trim());
                int id = -1;
                if (a[0].trim().equals("PRIVATE")) id = schedulePrivateRide(a[1].trim(), a[4].trim(), slot, Integer.parseInt(a[6].trim()), driver);
                else if (a[0].trim().equals("SHARED")) {
                    String[] ids = a[6].split(";", -1);
                    int[] riders = new int[ids.length];
                    for (int i = 0; i < ids.length; i++) riders[i] = Integer.parseInt(ids[i].trim());
                    id = scheduleSharedRide(a[1].trim(), a[4].trim(), slot, riders, driver);
                }
                if (id != -1) loaded++;
            } catch (RuntimeException e) { /* Skip invalid record. */ }
        }
        return loaded;
    } catch (java.io.IOException e) { return -1; }
}

    @Override
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId) {
    IRider rider = searchRiderById(riderId);
    IDriver driver = searchDriverById(driverId);
    if (rider == null || driver == null || timeSlot == null || pickupLocation == null || pickupLocation.isEmpty()
            || dropoffLocation == null || dropoffLocation.isEmpty()) return -1;
    if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot)) return -1;
    int id = nextRideId;
    IRide ride = new PrivateRide(id, pickupLocation, dropoffLocation, timeSlot, rider, driver);
    ridesById.insert(id, ride);
    addToNestedIndex(ridesByPickupLocation, pickupLocation, id, ride);
    addToNestedIndex(ridesByPickupTime, timeSlot.getStart(), id, ride);
    rider.getSchedule().insert(timeSlot, ride);
    driver.getSchedule().insert(timeSlot, ride);
    nextRideId++;
    return id;
}

    

    @Override
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId) {
    IDriver driver = searchDriverById(driverId);
    if (driver == null || timeSlot == null || riderIds == null || riderIds.length < 2
            || pickupLocation == null || pickupLocation.isEmpty() || dropoffLocation == null || dropoffLocation.isEmpty()) return -1;
    if (driver.getSchedule().findKey(timeSlot)) return -1;
    int id = nextRideId;
    ISharedRide ride = new SharedRide(id, pickupLocation, dropoffLocation, timeSlot, driver);
    for (int riderId : riderIds) {
        IRider rider = searchRiderById(riderId);
        if (rider == null || rider.getSchedule().findKey(timeSlot) || !ride.addParticipant(rider)) return -1;
    }
 ridesById.insert(id, ride);
    addToNestedIndex(ridesByPickupLocation, pickupLocation, id, ride);
    addToNestedIndex(ridesByPickupTime, timeSlot.getStart(), id, ride);
    driver.getSchedule().insert(timeSlot, ride);
    LinkedList<IRider> people = ride.getParticipants();
    people.findfirst();
    while (true) {
        people.retrieve().getSchedule().insert(timeSlot, ride);
        if (people.last()) break;
        people.findnext();
    }
    nextRideId++;
    return id;
}

    
    
    
    
    
    
   
    @Override
    public boolean cancelRide(int rideId) {
    if (!ridesById.findKey(rideId)) return false;
    IRide ride = ridesById.retrieve();
    ITimeSlot slot = ride.getTimeSlot();
    ride.getDriver().getSchedule().removeKey(slot);
    if (ride instanceof IPrivateRide) {
        ((IPrivateRide) ride).getRider().getSchedule().removeKey(slot);
    } else {
        LinkedList<IRider> people = ((ISharedRide) ride).getParticipants();
        if (!people.empty()) {
            people.findfirst();
            while (true) {
                people.retrieve().getSchedule().removeKey(slot);
                if (people.last()) break;
                people.findnext();
            }
        }
    }
    ridesById.removeKey(rideId);
    removeFromNestedIndex(ridesByPickupLocation, ride.getPickupLocation(), rideId);
    removeFromNestedIndex(ridesByPickupTime, slot.getStart(), rideId);
    return true;
}


    @Override
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
    if (pickupLocation != null && ridesByPickupLocation.findKey(pickupLocation))
        return ridesByPickupLocation.retrieve().inOrder();
    return new LinkedList<>();
}

    

    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
    IBST<Integer, IRide> result = new BST<>();
    if (riderName == null) return result.inOrder();
    LinkedList<IRider> people = searchRidersByName(riderName);
    if (!people.empty()) {
        people.findfirst();
        while (true) {
            LinkedList<IRide> schedule = people.retrieve().getSchedule().inOrder();
            if (!schedule.empty()) {
                schedule.findfirst();
                while (true) {
                    IRide ride = schedule.retrieve();
                    result.insert(ride.getRideId(), ride);
                    if (schedule.last()) break;
                    schedule.findnext();
                }
            }
            if (people.last()) break;
            people.findnext();
        }
    }
    return result.inOrder();
}

    

    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
    if (ridesById.findKey(rideId) && ridesById.retrieve() instanceof ISharedRide)
        return ((ISharedRide) ridesById.retrieve()).getParticipants();
    return new LinkedList<>();
}


    @Override
    public LinkedList<IRide> getAllRidesAlphabetically() {
    LinkedList<IRide> result = new LinkedList<>();
    LinkedList<IBST<Integer, IRide>> groups = ridesByPickupLocation.inOrder();
    if (!groups.empty()) {
        groups.findfirst();
        while (true) {
            LinkedList<IRide> group = groups.retrieve().inOrder();
            if (!group.empty()) {
                group.findfirst();
                while (true) {
                    result.insert(group.retrieve());
                    if (group.last()) break;
                    group.findnext();
                }
            }
            if (groups.last()) break;
            groups.findnext();
        }
    }
    return result;
}

   

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        throw new UnsupportedOperationException("TODO: Phase 2 pickup-time index");
    }

    // -------------------------- Tree statistics -------------------------
    @Overridepublic LinkedList<IRide> getAllRidesAlphabetically() {
    LinkedList<IRide> result = new LinkedList<>();
    LinkedList<IBST<Integer, IRide>> groups = ridesByPickupLocation.inOrder();
    if (!groups.empty()) {
        groups.findfirst();
        while (true) {
            LinkedList<IRide> group = groups.retrieve().inOrder();
            if (!group.empty()) {
                group.findfirst();
                while (true) {
                    result.insert(group.retrieve());
                    if (group.last()) break;
                    group.findnext();
                }
            }
            if (groups.last()) break;
            groups.findnext();
        }
    }
    return result;
}

    public int nbKeyCompRiderById(int riderId) {
        // TODO: Verify the exact nbKeyComp signature in IBST.java.
        throw new UnsupportedOperationException("TODO: verify IBST.nbKeyComp");
    }

    @Override
    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID: return ridersById.size();
            case RIDERS_BY_NAME: return ridersByName.size();
            case RIDERS_BY_HOME_CITY: return ridersByHomeCity.size();
            case DRIVERS_BY_ID: return driversById.size();
            case DRIVERS_BY_PLATE: return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE: return driversByVehicleType.size();
            
            case RIDES_BY_ID: return ridesById.size();
case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.size();
case RIDES_BY_PICKUP_TIME: return ridesByPickupTime.size();

            
            
            
            default: throw new UnsupportedOperationException("TODO: ride index size");
        }
    }

    @Override
    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID: return ridersById.height();
            case RIDERS_BY_NAME: return ridersByName.height();
            case RIDERS_BY_HOME_CITY: return ridersByHomeCity.height();
            case DRIVERS_BY_ID: return driversById.height();
            case DRIVERS_BY_PLATE: return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE: return driversByVehicleType.height();
            
            case RIDES_BY_ID: return ridesById.height();
case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.height();
case RIDES_BY_PICKUP_TIME: return ridesByPickupTime.height();

            
            
            default: throw new UnsupportedOperationException("TODO: ride index height");
        }
    }

    // ------------------------------ Helpers -----------------------------
    private <K extends Comparable<K>, T> void addToNestedIndex(
            IBST<K, IBST<Integer, T>> index, K key, int id, T obj) {
        if (index.findKey(key)) {
            index.retrieve().insert(id, obj);
        } else {
            IBST<Integer, T> inner = new BST<Integer, T>();
            inner.insert(id, obj);
            index.insert(key, inner);
        }
    }

    private <K extends Comparable<K>, T> void removeFromNestedIndex(
            IBST<K, IBST<Integer, T>> index, K key, int id) {
        if (index.findKey(key)) {
            IBST<Integer, T> inner = index.retrieve();
            inner.removeKey(id);
            if (inner.empty()) {
                index.removeKey(key);
            }
        }
    }
}
