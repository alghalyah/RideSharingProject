
package ds.project;

public class RideSharingSystem implements IRideSharingSystem {
    
private IBST<Integer, IRider> ridersById;
private IBST<String, IBST<Integer, IRider>> ridersByName;
private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

public RideSharingSystem() {
    ridersById = new BST<Integer, IRider>();
    ridersByName = new BST<String, IBST<Integer, IRider>>();
    ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();
}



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
            } catch (RuntimeException e) {
            }
        }
        return count;

    } catch (java.io.IOException e) {
        return -1;
    }
}

	

        int loadDriversFromCSV(String driversFilePath);

	// Schedules each line with schedulePrivateRide/scheduleSharedRide, in file order.
	int loadRidesFromCSV(String ridesFilePath);







// ---------------------------------------------------------------- riders
 
public boolean addRider(IRider rider) {
    if (rider == null) {
        return false;
    } //check if null 

    // checks if rider already exists using ID
    if (ridersById.findKey(rider.getId())) {
        return false;
    }

    // gets inserted into the regular bst by (rider id, the rider itself) 
    ridersById.insert(rider.getId(), rider);

    // using the helper method, it inserts the rider into the nested bst's
    addToNestedIndex(ridersByName, rider.getName(), rider.getId(), rider);
    addToNestedIndex(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);

    return true;
    // insertion in all three bst's completed , return true
}

public IRider searchRiderById(int riderId) {
    if(ridersById.findKey(riderId))
            return ridersById.retrieve();
    else
    return null;
    // not found , returns null
}

public LinkedList<IRider> searchRidersByName(String fullName) {
    if(ridersByName.findKey(fullName)) {
        //it searches the outer tree for the name 
        IBST<Integer, IRider> inner = ridersByName.retrieve();
    //since the name was found we take / retrieve the inner tree 
    return inner.inOrder();
    // inOrder returns a linked list of all nodes inincreasing order for the chosen name
}
    else
        // if the name wasnt  found we return an empty linked list
        return new LinkedList<IRider>();
}

public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
    if(ridersByHomeCity.findKey(homeCity)) {
        //it searches the outer tree for the home city 
        IBST<Integer, IRider> inner = ridersByHomeCity.retrieve();
    //since the home city was found we take / retrieve the inner tree 
    return inner.inOrder();
    // inOrder returns a linked list of all nodes inincreasing order for the chosen city
}
    else
        // if the city wasnt found we return an empty linked list
        return new LinkedList<IRider>();
}



public LinkedList<IRider> getAllRiders() {
    return ridersById.inOrder();
}
        

/// Removes the rider: their private rides are deleted, they are removed from
// their shared rides, and shared rides left with no riders are deleted.
// Deleted rides are removed from every index and schedule.

public boolean removeRider(int riderId) {
    // check if the rider exists
    if (!ridersById.findKey(riderId)) {
        return false;
    }
    IRider rider = ridersById.retrieve();

    // copy the rider's rides into a list
    LinkedList<IRide> myRides = rider.getSchedule().inOrder();

    //go through each of the rider's rides
    if (!myRides.empty()) {
        myRides.findfirst();
        while (true) {
            IRide ride = myRides.retrieve();

            if (ride instanceof IPrivateRide) {
                // only this rider is on it, so cancel the whole ride
                cancelRide(ride.getRideId());

            } else if (ride instanceof ISharedRide) {
                ISharedRide shared = (ISharedRide) ride;

                //take this rider off the ride
                shared.removeParticipantById(riderId);
                rider.getSchedule().removeKey(ride.getTimeSlot());

                // If no riders are left on it, cancel the whole ride
                if (shared.isEmpty()) {
                    cancelRide(ride.getRideId());
                }
            }

            if (myRides.last()) {
                break;
            }
            myRides.findnext();
        }
    }

    // remove the rider from the three rider bsts
    ridersById.removeKey(riderId);
    removeFromNestedIndex(ridersByName, rider.getName(), riderId);
    removeFromNestedIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
    // the saved rider object in the beginning comes to convienience here
    return true;
}
// --------------------------------------------------------------- drivers












// ----------------------------------------------------------------- rides











// ------------------------------------------------------- tree statistics







//------------------------------------------------------------helper methods


private <K extends Comparable<K>, T> void addToNestedIndex(
        IBST<K, IBST<Integer, T>> index, K key, int id, T obj) {

    if (index.findKey(key)) {
        // key already exists then it adds the object to its inner BST
        index.retrieve().insert(id, obj);
    } else {
        // first object with this key ---> create its inner BST
        IBST<Integer, T> inner = new BST<Integer, T>();
        inner.insert(id, obj);
        index.insert(key, inner);
    }
}

// Removes an object (by ID) from a nested index. If its inner BST becomes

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

