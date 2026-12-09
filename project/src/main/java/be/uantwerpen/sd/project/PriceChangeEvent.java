package be.uantwerpen.sd.project;

public record PriceChangeEvent(ItineraryItem item, int oldPrice, int newPrice) {
}