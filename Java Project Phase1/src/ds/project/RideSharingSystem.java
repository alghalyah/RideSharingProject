package ds.project;

public class RideSharingSystem implements IRideSharingSystem {

    // Rider indexes
    private final IBST<Integer, IRider> ridersById;
    private final IBST<String, IBST<Integer, IRider>> ridersByName;
    private final IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // Driver indexes
    private final IBST<Integer, IDriver> driversById;
    private final IBST<String, IDriver> driversByPlate;
    private final IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    // Ride indexes
    private final IBST<Integer, IRide> ridesById;
    private final IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private final IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    private int nextRideId = 1;

    // bonus question answer
    private boolean bonus = false;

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
    }

    // ---------------------------------------------------------------- csv loading
    @Override
    public int loadRidersFromCSV(String ridersFilePath) {
        int riderCount = 0;
        // bonus question answer
        IBST<Integer, IRider> sortedRiders = new BST<Integer, IRider>();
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
                    // bonus question answer
                    if (bonus) {
                        sortedRiders.insert(rider.getId(), rider);
                    } else if (addRider(rider)) {
                        riderCount++;
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    // Skip invalid records
                }
            }
            // bonus question answer
            if (bonus) {
                IRider[] sorted = new IRider[sortedRiders.size()];
                LinkedList<IRider> list = sortedRiders.inOrder();
                if (!list.empty()) {
                    list.findfirst();
                    for (int i = 0; i < sorted.length; i++) {
                        sorted[i] = list.retrieve();
                        if (!list.last()) {
                            list.findnext();
                        }
                    }
                }
                int[] lows = new int[2 * sorted.length + 1];
                int[] highs = new int[2 * sorted.length + 1];
                int head = 0;
                int tail = 0;
                lows[tail] = 0;
                highs[tail] = sorted.length - 1;
                tail++;
                while (head < tail) {
                    int low = lows[head];
                    int high = highs[head];
                    head++;
                    if (low > high) {
                        continue;
                    }
                    int mid = (low + high) / 2;
                    if (addRider(sorted[mid])) {
                        riderCount++;
                    }
                    // The left half and the right half are handled later
                    lows[tail] = low;
                    highs[tail] = mid - 1;
                    tail++;
                    lows[tail] = mid + 1;
                    highs[tail] = high;
                    tail++;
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
        // bonus question answer
        IBST<Integer, IDriver> sortedDrivers = new BST<Integer, IDriver>();
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.FileReader(driversFilePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    int id = Integer.parseInt(parts[0].trim());
                    Driver driver = new Driver(id, parts[1].trim(), parts[2].trim(),
                            parts[3].trim(),
                            VehicleType.valueOf(parts[4].trim().toUpperCase().replace(' ', '_')));
                    // bonus question answer
                    if (bonus) {
                        sortedDrivers.insert(driver.getId(), driver);
                    } else if (addDriver(driver)) {
                        // Count only drivers successfully added to all three indexes
                        driverCount++;
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    // Skip invalid records
                }
            }
            // bonus question answer
            if (bonus) {
                IDriver[] sorted = new IDriver[sortedDrivers.size()];
                LinkedList<IDriver> list = sortedDrivers.inOrder();
                if (!list.empty()) {
                    list.findfirst();
                    for (int i = 0; i < sorted.length; i++) {
                        sorted[i] = list.retrieve();
                        if (!list.last()) {
                            list.findnext();
                        }
                    }
                }
                int[] lows = new int[2 * sorted.length + 1];
                int[] highs = new int[2 * sorted.length + 1];
                int head = 0;
                int tail = 0;
                lows[tail] = 0;
                highs[tail] = sorted.length - 1;
                tail++;
                while (head < tail) {
                    int low = lows[head];
                    int high = highs[head];
                    head++;
                    if (low > high) {
                        continue;
                    }
                    int mid = (low + high) / 2;
                    if (addDriver(sorted[mid])) {
                        driverCount++;
                    }
                    // The left half and the right half are handled later
                    lows[tail] = low;
                    highs[tail] = mid - 1;
                    tail++;
                    lows[tail] = mid + 1;
                    highs[tail] = high;
                    tail++;
                }
            }
            return driverCount;
        } catch (java.io.IOException e) {
            return -1;
        }
    }

    @Override
    public int loadRidesFromCSV(String ridesFilePath) {
        int loaded = 0;
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.FileReader(ridesFilePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] a = line.split(",", -1);
                    if (a.length != 7) {
                        continue;
                    }
                    String[] start = a[2].trim().split("[/ :]+");
                    String[] end = a[3].trim().split("[/ :]+");
                    ITimeSlot slot = new TimeSlot(
                            new DateTime(Integer.parseInt(start[2]), Integer.parseInt(start[0]),
                                    Integer.parseInt(start[1]), Integer.parseInt(start[3]),
                                    Integer.parseInt(start[4])),
                            new DateTime(Integer.parseInt(end[2]), Integer.parseInt(end[0]),
                                    Integer.parseInt(end[1]), Integer.parseInt(end[3]),
                                    Integer.parseInt(end[4])));
                    int driver = Integer.parseInt(a[5].trim());
                    int id = -1;
                    if (a[0].trim().equals("PRIVATE")) {
                        id = schedulePrivateRide(a[1].trim(), a[4].trim(), slot,
                                Integer.parseInt(a[6].trim()), driver);
                    } else if (a[0].trim().equals("SHARED")) {
                        String[] ids = a[6].split(";", -1);
                        int[] riders = new int[ids.length];
                        for (int i = 0; i < ids.length; i++) {
                            riders[i] = Integer.parseInt(ids[i].trim());
                        }
                        id = scheduleSharedRide(a[1].trim(), a[4].trim(), slot, riders, driver);
                    }
                    if (id != -1) {
                        loaded++;
                    }
                } catch (RuntimeException e) {
                    // Skip invalid record
                }
            }
            return loaded;
        } catch (java.io.IOException e) {
            return -1;
        }
    }

    // ---------------------------------------------------------------- riders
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

    // ---------------------------------------------------------------- drivers
    @Override
    public boolean addDriver(IDriver driver) {
        if (driver == null) {
            return false;
        }
        if (driversById.findKey(driver.getId())
                || driversByPlate.findKey(driver.getVehiclePlate())) {
            return false;
        }
        // Insert the driver into all three driver indexes
        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        addToNestedIndex(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }

    @Override
    public IDriver searchDriverById(int driverId) {
        if (driversById.findKey(driverId)) {
            return driversById.retrieve();
        }
        return null;
    }

    @Override
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        if (driversByVehicleType.findKey(vehicleType)) {
            return driversByVehicleType.retrieve().inOrder();
        }
        return new LinkedList<IDriver>();
    }

    @Override
    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    @Override
    public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);
        if (driver == null) {
            return false;
        }
        // Copy the driver's rides before modifying schedules
        LinkedList<IRide> allRides = driver.getSchedule().inOrder();
        if (!allRides.empty()) {
            allRides.findfirst();
            while (true) {
                IRide ride = allRides.retrieve();
                if (!cancelRide(ride.getRideId())) {
                    return false;
                }
                if (allRides.last()) {
                    break;
                }
                allRides.findnext();
            }
        }
        // Remove the driver from the three driver indexes
        driversById.removeKey(driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromNestedIndex(driversByVehicleType, driver.getVehicleType(), driverId);
        return true;
    }

    // ---------------------------------------------------------------- rides
    @Override
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, int riderId, int driverId) {
        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);
        if (rider == null || driver == null || timeSlot == null
                || pickupLocation == null || pickupLocation.isEmpty()
                || dropoffLocation == null || dropoffLocation.isEmpty()) {
            return -1;
        }
        if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot)) {
            return -1;
        }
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
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, int[] riderIds, int driverId) {
        IDriver driver = searchDriverById(driverId);
        if (driver == null || timeSlot == null || riderIds == null || riderIds.length < 2
                || pickupLocation == null || pickupLocation.isEmpty()
                || dropoffLocation == null || dropoffLocation.isEmpty()) {
            return -1;
        }
        if (driver.getSchedule().findKey(timeSlot)) {
            return -1;
        }
        int id = nextRideId;
        ISharedRide ride = new SharedRide(id, pickupLocation, dropoffLocation, timeSlot, driver);
        for (int riderId : riderIds) {
            IRider rider = searchRiderById(riderId);
            if (rider == null || rider.getSchedule().findKey(timeSlot)
                    || !ride.addParticipant(rider)) {
                return -1;
            }
        }
        ridesById.insert(id, ride);
        addToNestedIndex(ridesByPickupLocation, pickupLocation, id, ride);
        addToNestedIndex(ridesByPickupTime, timeSlot.getStart(), id, ride);
        driver.getSchedule().insert(timeSlot, ride);
        LinkedList<IRider> people = ride.getParticipants();
        people.findfirst();
        while (true) {
            people.retrieve().getSchedule().insert(timeSlot, ride);
            if (people.last()) {
                break;
            }
            people.findnext();
        }
        nextRideId++;
        return id;
    }

    @Override
    public boolean cancelRide(int rideId) {
        if (!ridesById.findKey(rideId)) {
            return false;
        }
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
                    if (people.last()) {
                        break;
                    }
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
        if (pickupLocation != null && ridesByPickupLocation.findKey(pickupLocation)) {
            return ridesByPickupLocation.retrieve().inOrder();
        }
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        IBST<Integer, IRide> result = new BST<>();
        if (riderName == null) {
            return result.inOrder();
        }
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
                        if (schedule.last()) {
                            break;
                        }
                        schedule.findnext();
                    }
                }
                if (people.last()) {
                    break;
                }
                people.findnext();
            }
        }
        return result.inOrder();
    }

    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (ridesById.findKey(rideId) && ridesById.retrieve() instanceof ISharedRide) {
            return ((ISharedRide) ridesById.retrieve()).getParticipants();
        }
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
                        if (group.last()) {
                            break;
                        }
                        group.findnext();
                    }
                }
                if (groups.last()) {
                    break;
                }
                groups.findnext();
            }
        }
        return result;
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        LinkedList<IRide> result = new LinkedList<>();
        if (from == null || to == null || from.compareTo(to) > 0) {
            return result;
        }
        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupTime.rangeSearch(from, to);
        if (!groups.empty()) {
            groups.findfirst();
            while (true) {
                LinkedList<IRide> group = groups.retrieve().inOrder();
                if (!group.empty()) {
                    group.findfirst();
                    while (true) {
                        result.insert(group.retrieve());
                        if (group.last()) {
                            break;
                        }
                        group.findnext();
                    }
                }
                if (groups.last()) {
                    break;
                }
                groups.findnext();
            }
        }
        return result;
    }

    @Override
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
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

    // ---------------------------------------------------------------- tree statistics
    @Override
    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    @Override
    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.size();
            case RIDERS_BY_NAME:
                return ridersByName.size();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.size();
            case DRIVERS_BY_ID:
                return driversById.size();
            case DRIVERS_BY_PLATE:
                return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.size();
            case RIDES_BY_ID:
                return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.size();
            default:
                throw new UnsupportedOperationException("Unknown index");
        }
    }

    @Override
    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.height();
            case RIDERS_BY_NAME:
                return ridersByName.height();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.height();
            case DRIVERS_BY_ID:
                return driversById.height();
            case DRIVERS_BY_PLATE:
                return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.height();
            case RIDES_BY_ID:
                return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.height();
            default:
                throw new UnsupportedOperationException("Unknown index");
        }
    }

    // ---------------------------------------------------------------- helpers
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