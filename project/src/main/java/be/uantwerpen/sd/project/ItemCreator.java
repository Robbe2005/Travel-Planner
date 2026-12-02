package be.uantwerpen.sd.project;

public abstract class ItemCreator {
    public abstract ItineraryItem createItem(int id, String title, int price, int date, String description, String location);

}
