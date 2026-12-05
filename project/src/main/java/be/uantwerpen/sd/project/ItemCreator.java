package be.uantwerpen.sd.project;

public abstract class ItemCreator {

    public ItineraryItem create(int id, String title, String description, int price, ItemDetails details) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        return createItem(id, title, description, price, details);
    }

    protected abstract ItineraryItem createItem(int id, String title, String description, int price, ItemDetails details);
}