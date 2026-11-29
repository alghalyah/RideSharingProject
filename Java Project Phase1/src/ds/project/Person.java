/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.project;

import ds.project.IRide;

/**
 *
 * @author alghalyah
 */
 abstract class Person implements IPerson {
     
    private String name;
    private String phoneNumber;
    private final int id;
    private IBST<ITimeSlot> IRide> schedule = new BST<ITimeSlot, IRide>();
    
    public Person(int id, String name , String phoneNumber ) {
        this.id =id;
        this.name = name;
        setPhoneNumber(phoneNumber);
    }
    
    public int getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }

        
    public String getPhoneNumber() {
        return phoneNumber;
    }
 
        
  public void setPhoneNumber(String phoneNumber) {
    if (phoneNumber == null || phoneNumber.length() != 10)
        throw new IllegalArgumentException(
            "Phone number must contain exactly 10 digits"
        );
// checks if phone number is appropriate length
    for (int i = 0; i < phoneNumber.length(); i++) {
        if (!Character.isDigit(phoneNumber.charAt(i)))
            throw new IllegalArgumentException(
                "Please enter digits only"
            );
    }//makes sure the phone number consists of digits only

    this.phoneNumber = phoneNumber;
}
 
 public IBST<ITimeSlot, IRide> getSchedule() {
     return schedule;
 }

           
    
 @Override   
    public abstract String toString();

    
}
