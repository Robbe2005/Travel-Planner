package be.uantwerpen.sd.project;

public class TransportItem extends ItineraryItem {

    public TransportItem(int id, String title, int price, int date, String description, String location) {
        super(id, title, price, date, description, location);
    }

    @Override
    public String getType() {
        return "Transport";
    }
}
