package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TripManager {
    private static volatile TripManager instance;
    private List<Trip> trips = new ArrayList<>();
    private List<Traveller> travellers = new ArrayList<>();
    private int lastId = 0;

    private TripManager() { }

    public static TripManager getInstance() {
        if (instance == null) {
            synchronized (TripManager.class) {
                if (instance == null) {
                    instance = new TripManager();
                }
            }
        }
        return instance;
    }

    public Trip addTrip(int id, String name, int startDate, int endDate) { //creates trip object
        Trip trip = new Trip(id, name, startDate, endDate);
        trips.add(trip);
        return trip;
    }

    public void removeTrip(int id){ //removes trip with given id
        for (Trip trip : trips) {
            if (trip.getId() == id) {
                trips.remove(trip);
                break; //only one trip can have a given id
            }
        }
    }

    public Traveller addTraveller(String name, int age, String contactInfo, String nationality) {
        int id;
        id = lastId + 1;
        lastId = id;
        Traveller traveller = new Traveller(name, age, contactInfo, nationality, id);
        travellers.add(traveller);
        return traveller;
    }

    public void removeTraveller(int id){
        for (Traveller traveller: travellers) {
            if (traveller.getId() == id) {
                travellers.remove(traveller);
                break;
            }
        }
    }

    public List<Trip> getTrips() {
        return Collections.unmodifiableList(trips);
    }

    public List<Traveller> getTravellers() {
        return Collections.unmodifiableList(travellers);
    }
}