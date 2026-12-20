package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.ItemDetails;

/**
 * What the user filled in on the "add item" form. The view hands this to the controller,
 * which decides how (and with which creator) the actual model object is built.
 */
public record NewItemRequest(String title, String description, int priceCents, ItemDetails details) {
}
