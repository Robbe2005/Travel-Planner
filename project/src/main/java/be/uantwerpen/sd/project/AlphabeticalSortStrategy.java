package be.uantwerpen.sd.project;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Orders the items alphabetically by title, ignoring upper/lower case and handling accents (e.g. "Écluse").
 */
public class AlphabeticalSortStrategy implements ItemSortStrategy {

    @Override
    public String getName() {
        return "Title (A-Z)";
    }

    @Override
    public List<ItineraryItem> sort(List<ItineraryItem> items) {
        Collator collator = Collator.getInstance();
        collator.setStrength(Collator.SECONDARY); // letters and accents matter, case does not
        List<ItineraryItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparing(ItineraryItem::getTitle, collator));
        return sorted;
    }
}
