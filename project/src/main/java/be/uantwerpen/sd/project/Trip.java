package be.uantwerpen.sd.project;

import java.util.List;
import java.util.ArrayList;

public class Trip {
    private int id;
    private String name;
    private int startDate;
    private int endDate;
    private int pricePerNight;
    private List<Traveller> travellers = new ArrayList<>();
    private List<ItineraryItem> items = new ArrayList<>();

    public Trip(int id, String name, int startDate, int endDate, int pricePerNight) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.pricePerNight = pricePerNight;
    }

    public int getId() {
        return id;
    }

    public void changeId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void changeName(String name) {
        this.name = name;
    }

    public int getStartDate() {
        return startDate;
    }

    public void changeStartDate(int startDate) {
        this.startDate = startDate;
    }

    public int getEndDate() {
        return endDate;
    }

    public void changeEndDate(int endDate) {
        this.endDate = endDate;
    }

    public List<Traveller> getTravellers() {
        return travellers;
    }

    public void addTraveller(Traveller traveller) {
        if (!travellers.contains(traveller)) {
            travellers.add(traveller);
        }
    }

    public void removeTraveller(Traveller traveller) {
        travellers.remove(traveller);
    }

    public List<ItineraryItem> getItineraryItems() {
        return items;
    }

    public void addItineraryItem(ItineraryItem item) {
        if (!items.contains(item)) {
            items.add(item);
        }
    }

    public void removeItineraryItem(ItineraryItem item) {
        items.remove(item);
    }

    public int getPricePerNight(){
        return pricePerNight;
    }

    public void changePricePerNight(int pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public int getTotalPrice() {
        int nights = Math.max(0, endDate - startDate);
        int totalPrice = nights * pricePerNight;
        for (ItineraryItem item : items) {
            totalPrice += item.getPrice();
        }
        return totalPrice;
    }
}
