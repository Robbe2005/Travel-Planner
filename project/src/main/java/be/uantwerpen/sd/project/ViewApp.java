package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.List;

public class ViewApp {
    public static void main(String[] args) {
        // 1. Trip en reizigers aanmaken en koppelen
        Trip trip = new Trip(1, "Citytrip Parijs", 20261210, 20261212);

        Traveller alice = new Traveller("Alice", 22, "alice@example.com", "BE", 1);
        Traveller bob = new Traveller("Bob", 24, "bob@example.com", "NL", 2);

        trip.addTraveller(alice);
        trip.addTraveller(bob);

        // 2. Items aanmaken via Factory Method creators en toevoegen aan de Trip
        ItemCreator transportCreator = new TransportCreator();
        ItemCreator activityCreator = new ActivityCreator();

        ItineraryItem train = transportCreator.create(
                1,
                "Trein naar Parijs",
                "Snelle verbinding",
                70000,
                new ItemDetails.TransportDetails(
                        "Antwerpen-Centraal",
                        "Parijs",
                        "08:15",
                        "10:12"
                )
        );

        ItineraryItem louvre = activityCreator.create(
                2,
                "Louvre bezoek",
                "Rondleiding door Louvre",
                2100,
                new ItemDetails.ActivityDetails(
                        "Louvre",
                        "10u",
                        67
                )
        );

        trip.addItineraryItem(train);
        trip.addItineraryItem(louvre);

        System.out.println("Startprijs trip: " + (trip.getTotalPrice() / 100.0) + " EUR");

        // 3. Prijs wijzigen via Trip -> triggert Observer notificaties naar Alice en Bob
        System.out.println("\n--- Prijs van trein wijzigen ---");
        trip.changeItemPrice(train, 75000);

        // 4. Zelfde prijs doorgeven -> mag geen onnodige notificatie sturen
        System.out.println("\n--- Zelfde prijs nogmaals doorgeven ---");
        trip.changeItemPrice(train, 75000);

        // 5. Nieuwe totale trip-prijs tonen
        System.out.println("\nNieuwe totale prijs trip: " + (trip.getTotalPrice() / 100.0) + " EUR");
    }
}