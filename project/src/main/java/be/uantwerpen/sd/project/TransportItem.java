package be.uantwerpen.sd.project;

import java.time.LocalDateTime;

public class TransportItem extends ItineraryItem {
    private String departureLocation;
    private String arrivalLocation;
    private String departureTime;
    private String arrivalTime;

    public TransportItem(int id, String title, String description, int price, String departureLocation, String arrivalLocation, String departureTime, String arrivalTime) {
        super(id, title, description, price);
        this.departureLocation = departureLocation;
        this.arrivalLocation = arrivalLocation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public String getDepartureLocation() {
        return departureLocation;
    }

    public void changeDepartureLocation(String departureLocation) {
        this.departureLocation = departureLocation;
    }

    public String getArrivalLocation() {
        return arrivalLocation;
    }

    public void changeArrivalLocation(String arrivalLocation) {
        this.arrivalLocation = arrivalLocation;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void changeDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void changeArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    @Override
    public String getType() {
        return "Transport";
    }
}