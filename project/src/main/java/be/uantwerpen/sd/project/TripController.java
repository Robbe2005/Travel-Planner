package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.ActivityCreator;
import be.uantwerpen.sd.project.AlphabeticalSortStrategy;
import be.uantwerpen.sd.project.HospitalityCreator;
import be.uantwerpen.sd.project.InsertionOrderStrategy;
import be.uantwerpen.sd.project.ItemCreator;
import be.uantwerpen.sd.project.ItemDetails;
import be.uantwerpen.sd.project.ItemSortStrategy;
import be.uantwerpen.sd.project.ItemSorter;
import be.uantwerpen.sd.project.ItineraryItem;
import be.uantwerpen.sd.project.PriceSortStrategy;
import be.uantwerpen.sd.project.PriceChangeEvent;
import be.uantwerpen.sd.project.TransportCreator;
import be.uantwerpen.sd.project.Traveller;
import be.uantwerpen.sd.project.Trip;
import be.uantwerpen.sd.project.TripManager;
import be.uantwerpen.sd.project.view.MainView;
import be.uantwerpen.sd.project.view.NewItemRequest;
import be.uantwerpen.sd.project.view.NewTripRequest;
import be.uantwerpen.sd.project.view.TravellerRequest;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Connects the view and the model: translates what the user does in the view into model calls
 * and tells the view to update afterwards. Neither the view nor the model knows about the other's internals.
 */
public class TripController {

    private final TripManager model;
    private final MainView view;

    private final ItemCreator transportCreator = new TransportCreator();
    private final ItemCreator hospitalityCreator = new HospitalityCreator();
    private final ItemCreator activityCreator = new ActivityCreator();

    // Strategy pattern: the available ways to order the itinerary, and the context that applies the chosen one.
    private final List<ItemSortStrategy> sortStrategies = List.of(
            new InsertionOrderStrategy(),
            new PriceSortStrategy(),
            new AlphabeticalSortStrategy());
    private final ItemSorter sorter = new ItemSorter(sortStrategies.get(0));

    private Trip selectedTrip;
    private int nextItemId;
    private int nextTripId;

    public TripController(TripManager model, MainView view) {
        this.model = model;
        this.view = view;
        this.nextItemId = highestItemId() + 1;
        this.nextTripId = highestTripId() + 1;

        view.setOnTripSelected(this::selectTrip);
        view.setOnAddItem(this::addItem);
        view.setOnRemoveItem(this::removeItem);
        view.setOnChangePrice(this::changePrice);
        view.setOnAddTrip(this::addTrip);
        view.setOnRemoveTrip(this::removeTrip);
        view.setOnAddTraveller(this::addTraveller);
        view.setOnRemoveTraveller(this::removeTraveller);
        view.setAvailableTravellers(this::availableTravellers);
        view.setOnSortStrategySelected(this::changeSortStrategy);
        view.setSortStrategies(sortStrategies);

        subscribeToTripEvents();

        List<Trip> trips = model.getTrips();
        view.showTrips(trips);
        if (!trips.isEmpty()) {
            view.selectTrip(trips.get(0));
        }
    }

    // ---------------------------------------------------------------- use cases

    private void selectTrip(Trip trip) {
        selectedTrip = trip;
        view.showTrip(trip, orderedItems(trip));
    }

    private void addItem(NewItemRequest request) {
        if (selectedTrip == null) {
            return;
        }
        try {
            ItemCreator creator = creatorFor(request.details());
            ItineraryItem item = creator.create(
                    nextItemId,
                    request.title(),
                    request.description(),
                    request.priceCents(),
                    request.details());
            nextItemId++;
            selectedTrip.addItineraryItem(item);
            refreshView();
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    private void removeItem(ItineraryItem item) {
        if (selectedTrip == null) {
            return;
        }
        selectedTrip.removeItineraryItem(item);
        refreshView();
    }

    private void changePrice(ItineraryItem item, int newPriceCents) {
        if (selectedTrip == null) {
            return;
        }
        if (newPriceCents < 0) {
            view.showError("Price cannot be negative");
            return;
        }
        // The Trip notifies all its observers: the travellers and this controller (see subscribeToTripEvents).
        selectedTrip.changeItemPrice(item, newPriceCents);
        refreshView();
    }

    private void addTrip(NewTripRequest request) {
        Trip trip = model.addTrip(nextTripId, request.name(), request.startDate(), request.endDate());
        nextTripId++;
        observeTrip(trip);
        view.showTrips(model.getTrips());
        view.selectTrip(trip);
    }

    private void removeTrip(Trip trip) {
        model.removeTrip(trip.getId());
        selectTrip(null);
        List<Trip> trips = model.getTrips();
        view.showTrips(trips);
        if (!trips.isEmpty()) {
            view.selectTrip(trips.get(0));
        }
    }

    private void addTraveller(TravellerRequest request) {
        if (selectedTrip == null) {
            return;
        }
        Traveller traveller = switch (request) {
            case TravellerRequest.Existing existing -> existing.traveller();
            case TravellerRequest.Created created -> model.addTraveller(
                    created.name(), created.age(), created.contactInfo(), created.nationality());
        };
        // Trip.addTraveller also registers the traveller as an Observer of the trip.
        selectedTrip.addTraveller(traveller);
        refreshView();
    }

    private void removeTraveller(Traveller traveller) {
        if (selectedTrip == null) {
            return;
        }
        // Only removes the traveller from this trip (and from the trip's observers); the traveller still exists.
        selectedTrip.removeTraveller(traveller);
        refreshView();
    }

    private List<Traveller> availableTravellers() {
        return model.getTravellers().stream()
                .filter(traveller -> selectedTrip == null || !selectedTrip.getTravellers().contains(traveller))
                .toList();
    }

    private void changeSortStrategy(ItemSortStrategy strategy) {
        sorter.changeStrategy(strategy);
        refreshView();
    }

    // ---------------------------------------------------------------- helpers

    /** The trip's items in the order of the currently chosen strategy (the trip's own list is not reordered). */
    private List<ItineraryItem> orderedItems(Trip trip) {
        return trip == null ? List.of() : sorter.sort(trip.getItineraryItems());
    }

    private void refreshView() {
        view.refresh(orderedItems(selectedTrip));
    }

    private ItemCreator creatorFor(ItemDetails details) {
        return switch (details) {
            case ItemDetails.TransportDetails transport -> transportCreator;
            case ItemDetails.HospitalityDetails hospitality -> hospitalityCreator;
            case ItemDetails.ActivityDetails activity -> activityCreator;
        };
    }

    /** The controller is one more Observer of every Trip, next to the travellers. */
    private void subscribeToTripEvents() {
        for (Trip trip : model.getTrips()) {
            observeTrip(trip);
        }
    }

    private void observeTrip(Trip trip) {
        trip.addObserver((event, payload) -> onTripEvent(trip, event, payload));
    }

    /** Same "priceChanged" event the travellers receive; here it is turned into a line for the notification panel. */
    private void onTripEvent(Trip trip, String event, Object payload) {
        if ("priceChanged".equals(event) && payload instanceof PriceChangeEvent change) {
            String notified = trip.getTravellers().stream()
                    .map(Traveller::getName)
                    .collect(Collectors.joining(", "));
            view.addNotification("Price of '" + change.item().getTitle() + "' in '" + trip.getName()
                    + "' changed from " + euros(change.oldPrice()) + " to " + euros(change.newPrice())
                    + ". Travellers notified: " + (notified.isEmpty() ? "nobody" : notified));
        }
    }

    private static String euros(int cents) {
        return String.format(Locale.ROOT, "%.2f EUR", cents / 100.0);
    }

    private int highestTripId() {
        int highest = 0;
        for (Trip trip : model.getTrips()) {
            highest = Math.max(highest, trip.getId());
        }
        return highest;
    }

    private int highestItemId() {
        int highest = 0;
        for (Trip trip : model.getTrips()) {
            for (ItineraryItem item : trip.getItineraryItems()) {
                highest = Math.max(highest, item.getId());
            }
        }
        return highest;
    }
}
