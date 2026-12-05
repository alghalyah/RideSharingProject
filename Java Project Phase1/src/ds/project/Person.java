
package ds.project;

public abstract class Person implements IPerson {

    private final String name;
    private String phoneNumber;
    private final int id;
    private final IBST<ITimeSlot, IRide> schedule = new BST<ITimeSlot, IRide>();

    public Person(int id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        setPhoneNumber(phoneNumber);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 10) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits"
            );
        }
// checks if phone number is appropriate length
        for (int i = 0; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i))) {
                throw new IllegalArgumentException(
                        "Please enter digits only"
                );
            }
        }//makes sure the phone number consists of digits only

        this.phoneNumber = phoneNumber;
    }

    @Override
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    @Override
    public abstract String toString();

}
