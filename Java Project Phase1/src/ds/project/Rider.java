package ds.project;

public class Rider extends Person implements IRider {

    private final String email;
    private final String homeCity;

    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        this.email = email;
        this.homeCity = homeCity;
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public String getHomeCity() {
        return homeCity;
    }

    @Override
    public int compareTo(IRider other) {
        return Integer.compare(this.getId(), other.getId());
    }

    @Override
    public String toString() {
        return "Name: " + getName() + " Phone Number: " + getPhoneNumber()
                + " ID: " + getId() + " Email: " + email
                + " Home City: " + homeCity;
    }

}
