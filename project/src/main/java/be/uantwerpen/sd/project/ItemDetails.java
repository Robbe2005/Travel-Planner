package be.uantwerpen.sd.project;

public sealed interface ItemDetails
        permits ItemDetails.TransportDetails, ItemDetails.HospitalityDetails, ItemDetails.ActivityDetails {

    record TransportDetails(
            String departureLocation,
            String arrivalLocation,
            String departureTime,
            String arrivalTime
    ) implements ItemDetails {}

    record HospitalityDetails(
            String address,
            String checkIn,
            String checkOut
    ) implements ItemDetails {}

    record ActivityDetails(
            String location,
            String startTime,
            int durationMinutes
    ) implements ItemDetails {}
}