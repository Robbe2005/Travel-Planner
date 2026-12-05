package be.uantwerpen.sd.project;

public class HospitalityCreator extends ItemCreator {

    @Override
    protected ItineraryItem createItem(int id, String title, String description, int price, ItemDetails details) {
        if (!(details instanceof ItemDetails.HospitalityDetails hospitality)) {
            throw new IllegalArgumentException("Expected HospitalityDetails for HospitalityCreator");
        }
        return new HospitalityItem(
                id,
                title,
                description,
                price,
                hospitality.address(),
                hospitality.checkIn(),
                hospitality.checkOut()
        );
    }
}