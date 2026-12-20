package be.uantwerpen.sd.project;

import java.util.List;
import java.util.Objects;

/**
 * Context of the Strategy pattern: sorts itinerary items with whichever strategy is currently chosen.
 * The strategy can be swapped at runtime.
 */
public class ItemSorter {
    private ItemSortStrategy strategy;

    public ItemSorter(ItemSortStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public ItemSortStrategy getStrategy() {
        return strategy;
    }

    public void changeStrategy(ItemSortStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public List<ItineraryItem> sort(List<ItineraryItem> items) {
        return strategy.sort(items);
    }
}
