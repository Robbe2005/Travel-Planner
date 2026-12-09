package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Trip implements Subject {
    private int id;
    private String name;
    private int startDate;
    private int endDate;
    private List<Traveller> travellers = new ArrayList<>();
    private List<ItineraryItem> items = new ArrayList<>();
    private final Set<Observer> observers = ConcurrentHashMap.newKeySet();

    public Trip(int id, String name, int startDate, int endDate) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    public void addObserver(Observer o) {
        if (o != null) {
            observers.add(o);
        }
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers(String event, Object payload) {
        for (Observer o : observers) {
            o.update(event, payload);
        }
    }

    public void changeItemPrice(ItineraryItem item, int newPrice) {
        if (item == null || !items.contains(item)) {
            return;
        }
        int oldPrice = item.getPrice();
        if (oldPrice != newPrice) {
            item.changePrice(newPrice);
            notifyObservers("priceChanged", new PriceChangeEvent(item, oldPrice, newPrice));
        }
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
        if (traveller != null && !travellers.contains(traveller)) {
            travellers.add(traveller);
            addObserver(traveller);
        }
    }

    public void removeTraveller(Traveller traveller) {
        if (travellers.remove(traveller)) {
            removeObserver(traveller);
        }
    }

    public List<ItineraryItem> getItineraryItems() {
        return items;
    }

    public void addItineraryItem(ItineraryItem item) {
        if (item != null && !items.contains(item)) {
            items.add(item);
        }
    }

    public void removeItineraryItem(ItineraryItem item) {
        items.remove(item);
    }

    public int getTotalPrice() {
        int totalPrice = 0;
        for (ItineraryItem item : items) {
            totalPrice += item.getPrice();
        }
        return totalPrice;
    }
}