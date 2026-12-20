package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the items in the order in which they were added to the trip.
 */
public class InsertionOrderStrategy implements ItemSortStrategy {

    @Override
    public String getName() {
        return "Order added";
    }

    @Override
    public List<ItineraryItem> sort(List<ItineraryItem> items) {
        return new ArrayList<>(items);
    }
}
