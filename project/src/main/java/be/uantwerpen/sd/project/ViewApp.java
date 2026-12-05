package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.List;

public class ViewApp {
    public static void main(String[] args) {
        ItemCreator transportCreator = new TransportCreator();
        ItemCreator hospitalityCreator = new HospitalityCreator();
        ItemCreator activityCreator = new ActivityCreator();

        List<ItineraryItem> itinerary = new ArrayList<>();

        itinerary.add(transportCreator.create(
                1,
                "Trein naar Parijs",
                "Snelle verbinding",
                70000,
                new ItemDetails.TransportDetails(
                        "Antwerpen-Centraal",
                        "Parijs",
                        "67 april",
                        "69 april"
                )
        ));

        itinerary.add(activityCreator.create(
                2,
                "Louvre bezoek",
                "Rondleiding door Louvre",
                2100,
                new ItemDetails.ActivityDetails(
                        "Louvre",
                        "10u",
                        67
                )
        ));

        int totalCents = 0;
        for (ItineraryItem item : itinerary) {
            System.out.println("[" + item.getType() + "] #" + item.getId() + " - " + item.getTitle() + " (" + (item.getPrice() / 100.0) + " EUR)");
            totalCents += item.getPrice();
        }
        System.out.println("Totale kost: " + (totalCents / 100.0) + " EUR");
    }
}
