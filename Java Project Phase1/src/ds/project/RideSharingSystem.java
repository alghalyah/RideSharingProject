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
        throw new UnsupportedOperationException("TODO: Phase 2 ride CSV loading");
    }

    @Override
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, int riderId, int driverId) {
        throw new UnsupportedOperationException("TODO: Phase 2 private ride scheduling");
    }

    @Override
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, int[] riderIds, int driverId) {
        throw new UnsupportedOperationException("TODO: Phase 2 shared ride scheduling");
    }

    @Override
    public boolean cancelRide(int rideId) {
        throw new UnsupportedOperationException("TODO: Phase 2 ride cancellation");
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        throw new UnsupportedOperationException("TODO: Phase 2 pickup-location index");
    }

    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        throw new UnsupportedOperationException("TODO: Phase 2 rider schedule search");
    }

    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        throw new UnsupportedOperationException("TODO: Phase 2 shared ride participants");
    }

    @Override
    public LinkedList<IRide> getAllRidesAlphabetically() {
        throw new UnsupportedOperationException("TODO: Phase 2 alphabetical ride search");
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        throw new UnsupportedOperationException("TODO: Phase 2 pickup-time index");
    }

    // -------------------------- Tree statistics -------------------------
    @Override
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
