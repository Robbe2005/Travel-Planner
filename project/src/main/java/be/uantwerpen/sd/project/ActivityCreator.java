package be.uantwerpen.sd.project;

public class ActivityCreator extends ItemCreator {

    @Override
    protected ItineraryItem createItem(int id, String title, String description, int price, ItemDetails details) {
        if (!(details instanceof ItemDetails.ActivityDetails activity)) {
            throw new IllegalArgumentException("Expected ActivityDetails for ActivityCreator");
        }
        return new ActivityItem(
                id,
                title,
                description,
                price,
                activity.location(),
                activity.startTime(),
                activity.durationMinutes()
        );
    }
}