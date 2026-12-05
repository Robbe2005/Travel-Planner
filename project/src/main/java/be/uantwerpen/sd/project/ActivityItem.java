package be.uantwerpen.sd.project;

import java.time.LocalDateTime;

public class ActivityItem extends ItineraryItem {
    private String location;
    private String startTime;
    private int durationMinutes;

    public ActivityItem(int id, String title, String description, int price, String location, String startTime, int durationMinutes) {
        super(id, title, description, price);
        this.location = location;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
    }

    public String getLocation() {
        return location;
    }

    public void changeLocation(String location) {
        this.location = location;
    }

    public String getStartTime() {
        return startTime;
    }

    public void changeStartTime(String startTime) {
        this.startTime = startTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void changeDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getType() {
        return "Activity";
    }
}