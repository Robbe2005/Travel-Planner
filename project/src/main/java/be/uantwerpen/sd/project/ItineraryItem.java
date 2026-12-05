package be.uantwerpen.sd.project;

public abstract class ItineraryItem {
    private int id;
    private String title;
    private String description;
    private int price;

    public ItineraryItem(int id, String title, String description, int price) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void changeId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    public int getPrice() {
        return price;
    }

    public void changePrice(int price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public abstract String getType();
}
