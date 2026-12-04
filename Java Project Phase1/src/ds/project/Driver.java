/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.project;

/**
 *
 * @author alghalyah
 */
public class Driver extends Person implements IDriver {
   
    
    
    //Vehicle attributes as BST keys
    private final String  vehiclePlate;
    private  final VehicleType  vehicleType;
            
            
    public Driver(int id,String name , String phoneNumber , String vehiclePlate , VehicleType vehicleType) {
        
        //initialize inherited attributes
       super(id , name , phoneNumber);
        
        //validate the vehicle plate format
        if(vehiclePlate==null || !vehiclePlate.matches("[A-Z]{3}[0-9]{4}")){
            throw new IllegalArgumentException("Invalid vehicle plate") ;
        
        }
        
        //initialize imutable vehicle attributes
        this.vehiclePlate=vehiclePlate;
        this.vehicleType=vehicleType;
       
     
    }
    
    
    @Override
    public String getVehiclePlate(){
        return vehiclePlate;
    }

    
    
   
    
    @Override
       public VehicleType getVehicleType() {
            return vehicleType;
        }

    

        
        
        
        
        //Compare the drivers based on their unique IDs
        @Override
   public int compareTo(IDriver other) {
   return Integer.compare(this.getId(), other.getId());
   }
   
 @Override
public String toString() {
    return "Name: " + getName() + " Phone Number: " + getPhoneNumber()
            + " ID: " + getId() + " Vehicle Type: " + vehicleType
            + " Vehicle Plate: " + vehiclePlate;
}
            
          
}
    
    
