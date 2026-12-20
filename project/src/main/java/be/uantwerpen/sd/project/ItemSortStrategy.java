package be.uantwerpen.sd.project;

import java.util.List;

/**
 * Strategy: one way of ordering itinerary items.
 * Implementations return a new, sorted list and never change the list they receive.
 */
public interface ItemSortStrategy {

    /** Name shown to the user, e.g. in a drop-down. */
    String getName();

    List<ItineraryItem> sort(List<ItineraryItem> items);
}
