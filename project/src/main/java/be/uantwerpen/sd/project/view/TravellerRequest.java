package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.Traveller;

/**
 * What the user chose on the "add traveller" form: either an existing traveller to put on the trip,
 * or the data for a brand new traveller.
 */
public sealed interface TravellerRequest
        permits TravellerRequest.Existing, TravellerRequest.Created {

    record Existing(Traveller traveller) implements TravellerRequest { }

    record Created(String name, int age, String contactInfo, String nationality) implements TravellerRequest { }
}
