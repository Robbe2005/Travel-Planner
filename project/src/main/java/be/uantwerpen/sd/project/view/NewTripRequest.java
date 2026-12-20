package be.uantwerpen.sd.project.view;

/**
 * What the user filled in on the "add trip" form. Dates use the model's format: yyyyMMdd as an int.
 */
public record NewTripRequest(String name, int startDate, int endDate) {
}
