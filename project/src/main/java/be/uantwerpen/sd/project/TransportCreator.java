package be.uantwerpen.sd.project;

public class TransportCreator extends ItemCreator {

    @Override
    public ItineraryItem createItem(int id, String title, int price, int date, String description, String location) {
        return new TransportItem(id, title, price, date, description, location);
    }
}