package ds.project;

public class Driver extends Person implements IDriver {

    private final String vehiclePlate;
    private final VehicleType vehicleType;

    public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {

        //initialize inherited attributes
        super(id, name, phoneNumber);
        this.vehicleType = vehicleType;

        if (vehiclePlate == null || vehiclePlate.length() != 7) {
            throw new IllegalArgumentException("Plate length is invalid");
        }
        //checks if veichle plate is the appropriate length
        for (int i = 0; i < 3; i++) {
            if (!Character.isLetter(vehiclePlate.charAt(i))
                    || !Character.isUpperCase(vehiclePlate.charAt(i))) {
                throw new IllegalArgumentException("Plate must contain 3 upper case letters");
            }
        }
        //checks for 3 uppercase letters
        for (int i = 3; i < 7; i++) {
            if (!Character.isDigit(vehiclePlate.charAt(i))) {
                throw new IllegalArgumentException("Plate must contain 4 digits");
            }
        }
        //checks for 4 digits
        this.vehiclePlate = vehiclePlate;

    }

    @Override
    public String getVehiclePlate() {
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
