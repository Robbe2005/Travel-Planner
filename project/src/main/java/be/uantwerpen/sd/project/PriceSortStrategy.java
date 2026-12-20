package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Orders the items from cheapest to most expensive. Items with the same price keep their relative order.
 */
public class PriceSortStrategy implements ItemSortStrategy {

    @Override
    public String getName() {
        return "Price (low to high)";
    }

    @Override
    public List<ItineraryItem> sort(List<ItineraryItem> items) {
        List<ItineraryItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparingInt(ItineraryItem::getPrice));
        return sorted;
    }
}
