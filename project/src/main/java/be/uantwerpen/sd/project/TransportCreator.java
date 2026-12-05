package be.uantwerpen.sd.project;

public class TransportCreator extends ItemCreator {

    @Override
    protected ItineraryItem createItem(int id, String title, String description, int price, ItemDetails details) {
        if (!(details instanceof ItemDetails.TransportDetails transport)) {
            throw new IllegalArgumentException("Expected TransportDetails for TransportCreator");
        }
        return new TransportItem(
                id,
                title,
                description,
                price,
                transport.departureLocation(),
                transport.arrivalLocation(),
                transport.departureTime(),
                transport.arrivalTime()
        );
    }
}