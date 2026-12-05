/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ds.project;
import java.util.Scanner;
/**
 *
 * @author alghalyah
 */
public class JavaProjectPhase1 {

    
    
        
        public static Scanner input = new Scanner (System.in);
    public static IRideSharingSystem rideSharingSystem = new RideSharingSystem();
   
    public static void main(String[] args) {
        // TODO code application logic here
        
        //CSV loading methods return an int instead of a boolean in phase 2
   
       if (rideSharingSystem.loadRidersFromCSV("riders_100.csv") >= 0)
    System.out.println("Reading Riders file Successfully");

if (rideSharingSystem.loadDriversFromCSV("drivers_30.csv") >= 0)
    System.out.println("Reading Drivers file Successfully");

if (rideSharingSystem.loadRidesFromCSV("rides_40.csv") >= 0)
    System.out.println("Reading Rides file Successfully");
       int choice;
        System.out.println("Welcome to the Ride Sharing System!");
       
        do {
           
            System.out.println("\n\nPlease choose an option:");
            System.out.println("    1. List all riders.");
            System.out.println("    2. Search for a rider by ID.");
            System.out.println("    3. Search for riders by home city.");
            System.out.println("    4. List all rides alphabetically.");
            System.out.println("    5. Show rider or driver schedule.");
            System.out.println("    6. Show tree statistics.");
            System.out.println("    7. Add a rider.");
            System.out.println("    8. Search rides by pickup time range.");
            System.out.println("    9. Find available drivers.");
            System.out.println("    10. Add a ride.");
            System.out.println("    11. Cancel a ride.");
            System.out.println("    12. Remove a rider.");
            System.out.println("    0. Exit the program.");
           
         
            System.out.println("\nEnter your choice:");
           
            choice = input.nextInt();
           
            switch (choice)
            {
                case 1: //List all riders
                {
                   printRiders(rideSharingSystem.getAllRiders());
                }
                break;
                
                case 2: //Search for a rider and show key comparisons
                  {
    System.out.println("Enter rider ID:");
    int riderId = input.nextInt();

    IRider rider = rideSharingSystem.searchRiderById(riderId);

    if (rider == null)
        System.out.println("Not found");
    else
        System.out.println(rider);

    System.out.println("Key comparisons: " +
        rideSharingSystem.nbKeyCompRiderById(riderId));
    break;
}  
                    
               
                case 3: //Search for riders by home city
                {
                   System.out.println("Enter home city");
                   
                   input.nextLine();
                   String homeCity = input.nextLine();
                   
                   printRiders(rideSharingSystem.searchRidersByHomeCity(homeCity));
                }
                break;
               
                
                
               
                case 4: // List all rides alphabetically by pickup location
                {
    LinkedList<IRide> result = rideSharingSystem.getAllRidesAlphabetically();
    if (result.empty()) System.out.println("No results");
    else {
        result.findfirst();
        while (true) {
            System.out.println(result.retrieve());
            if (result.last()) break;
            result.findnext();
        }
    }
    break;
}

                case 5: // Show rider or driver schedule
                
                    { 

    System.out.println("Rider or Driver (R/D):");
    input.nextLine();
    String type = input.nextLine();

    System.out.println("Enter ID:");
    int id = input.nextInt();

    IPerson person = null;

    if (type.equalsIgnoreCase("R"))
        person = rideSharingSystem.searchRiderById(id);

    else if (type.equalsIgnoreCase("D"))
        person = rideSharingSystem.searchDriverById(id);

    if (person == null)
        System.out.println("Not found");
    else
        printRides(person.getSchedule().inOrder());

    break;
}
                    
                   // Show tree statistics 
                 case 6: { 

    for (IndexName index : IndexName.values()) {

        int size = rideSharingSystem.indexSize(index);
        int height = rideSharingSystem.indexHeight(index);

        int minHeight = (int) Math.ceil(
            Math.log(size + 1) / Math.log(2));

        System.out.println(index);
        System.out.println("Size: " + size);
        System.out.println("Height: " + height);
        System.out.println("Minimum height: " + minHeight);
    }

    break;
}   
                    
                    
               
                case 7: // add rider
                { 
    try {
        System.out.println("Enter rider ID:");
        int id = input.nextInt();
        input.nextLine();

        System.out.println("Enter rider name:");
        String name = input.nextLine();

        System.out.println("Enter rider email:");
        String email = input.nextLine();

        System.out.println("Enter rider phone number:");
        String phoneNumber = input.nextLine();

        System.out.println("Enter rider home city:");
        String homeCity = input.nextLine();

        IRider rider = new Rider(id, name, email, phoneNumber, homeCity);

        if (rideSharingSystem.addRider(rider))
            System.out.println("Rider added successfully");
        else
            System.out.println("Rider could not be added");

    } catch (IllegalArgumentException e) {
        System.out.println("Invalid: " + e.getMessage());
    }
    break;
}
                    
                    
                    
                    
                    
               
                case 8: //Search rides by pickup time and range
                {
                    input.nextLine(); // Clear the leftocer newline
    System.out.println("From (MM/DD/YYYY HH:MM):");
    String[] a = input.nextLine().trim().split("[/ :]+");
    System.out.println("To (MM/DD/YYYY HH:MM):");
    String[] b = input.nextLine().trim().split("[/ :]+");
    IDateTime from = new DateTime(Integer.parseInt(a[2]), Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[3]), Integer.parseInt(a[4]));
    IDateTime to = new DateTime(Integer.parseInt(b[2]), Integer.parseInt(b[0]), Integer.parseInt(b[1]), Integer.parseInt(b[3]), Integer.parseInt(b[4]));
    LinkedList<IRide> result = rideSharingSystem.searchRidesByPickupTimeRange(from, to);
    if (result.empty()) System.out.println("No results");
    else {
        result.findfirst();
        while (true) {
            System.out.println(result.retrieve());
            if (result.last()) break;
            result.findnext();
        }
    }
    break;
}

                
               
                case 9: // Find available drivers
               { 
    input.nextLine();

    System.out.println("Enter vehicle type:");
    VehicleType type = VehicleType.valueOf(
        input.nextLine().trim().toUpperCase());

    System.out.println("Start (MM/DD/YYYY HH:MM):");
    String[] a = input.nextLine().trim().split("[/ :]+");

    System.out.println("End (MM/DD/YYYY HH:MM):");
    String[] b = input.nextLine().trim().split("[/ :]+");

    IDateTime start = new DateTime(
        Integer.parseInt(a[2]),
        Integer.parseInt(a[0]),
        Integer.parseInt(a[1]),
        Integer.parseInt(a[3]),
        Integer.parseInt(a[4]));

    IDateTime end = new DateTime(
        Integer.parseInt(b[2]),
        Integer.parseInt(b[0]),
        Integer.parseInt(b[1]),
        Integer.parseInt(b[3]),
        Integer.parseInt(b[4]));

    ITimeSlot slot = new TimeSlot(start, end);

   LinkedList<IDriver> result =
    rideSharingSystem.findAvailableDrivers(slot, type);

if (result.empty())
    System.out.println("No results");
else {
    result.findfirst();
    while (true) {
        System.out.println(result.retrieve());
        if (result.last()) break;
        result.findnext();
    }
}
    
    
    
    break;
}
               
               case 10: // Schedule a private or shared ride
               {
                   input.nextLine();
    System.out.println("Private or shared (P/S):");
    String type = input.nextLine().trim();
    System.out.println("Pickup location:");
    String pickup = input.nextLine().trim();
    System.out.println("Dropoff location:");
    String dropoff = input.nextLine().trim();
    System.out.println("Start (MM/DD/YYYY HH:MM):");
    String[] a = input.nextLine().trim().split("[/ :]+");
    System.out.println("End (MM/DD/YYYY HH:MM):");
    String[] b = input.nextLine().trim().split("[/ :]+");
    ITimeSlot slot = new TimeSlot(new DateTime(Integer.parseInt(a[2]), Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[3]), Integer.parseInt(a[4])), new DateTime(Integer.parseInt(b[2]), Integer.parseInt(b[0]), Integer.parseInt(b[1]), Integer.parseInt(b[3]), Integer.parseInt(b[4])));
    System.out.println("Driver ID:");
    int driverId = Integer.parseInt(input.nextLine().trim());
    int id = -1;
    if (type.equalsIgnoreCase("P")) {
        System.out.println("Rider ID:");
        id = rideSharingSystem.schedulePrivateRide(pickup, dropoff, slot, Integer.parseInt(input.nextLine().trim()), driverId);
    } else if (type.equalsIgnoreCase("S")) {
        System.out.println("Rider IDs separated by ;:");
        String[] parts = input.nextLine().split(";", -1);
        int[] ids = new int[parts.length];
        for (int i = 0; i < ids.length; i++) ids[i] = Integer.parseInt(parts[i].trim());
        id = rideSharingSystem.scheduleSharedRide(pickup, dropoff, slot, ids, driverId);
    }
    System.out.println(id == -1 ? "Rejected" : "Ride ID: " + id);
    break;
}



                case 11: // Cancel a ride
                    {
    System.out.println("Ride ID:");
    int id = Integer.parseInt(input.nextLine().trim());
    System.out.println(rideSharingSystem.cancelRide(id) ? "Cancelled" : "Not found");
    break;
}

                    
                    
               
                case 12: //Remove a rider
               { 

    System.out.println("Enter rider ID:");
    int riderId = input.nextInt();

    if (rideSharingSystem.removeRider(riderId))
        System.out.println("Rider removed successfully");
    else
        System.out.println("Rider not found");

    break;
}
                    
                    
                    
                    
                case 0:
                    System.out.println("Goodbye!");   
                    break;

                default:
                    System.out.println("Bad choice! Try again `");
            }
            
        }while ( choice != 0);
       
    }
   




    private static void printRiders(LinkedList<IRider> list) {
        if (list.empty()) {
            System.out.println("no results");
        } else {
            list.findfirst();
            while (!list.last()) {
                System.out.println(list.retrieve());
                list.findnext();
            }
            System.out.println(list.retrieve());

        }
    }

            
            
     private static void printRides(LinkedList<IRide> list) {
        if (list.empty()) {
            System.out.println("no results");
        } else {
            list.findfirst();

            while (!list.last()) {
                System.out.println(list.retrieve());
                list.findnext();
            }
            System.out.println(list.retrieve());

        }
    }    
            
            
            private static IDateTime readDateTime(String date) {
    String[] parts = date.trim().split("[/ :]+");

    return new DateTime(
        Integer.parseInt(parts[2]),
        Integer.parseInt(parts[0]),
        Integer.parseInt(parts[1]),
        Integer.parseInt(parts[3]),
        Integer.parseInt(parts[4])
    );
}
        
    

}
