package be.uantwerpen.sd.project;

public class HospitalityItem extends ItineraryItem {
    private String address;
    private String checkIn;
    private String checkOut;

    public HospitalityItem(int id, String title, String description, int price, String address, String checkIn, String checkOut) {
        super(id, title, description, price);
        this.address = address;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public String getAddress() {
        return address;
    }

    public void changeAddress(String address) {
        this.address = address;
    }

    public String getCheckIn() {
        return checkIn;
    }

    public void changeCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public String getCheckOut() {
        return checkOut;
    }

    public void changeCheckOut(String checkOut) {
        this.checkOut = checkOut;
    }

    @Override
    public String getType() {
        return "Hospitality";
    }
}