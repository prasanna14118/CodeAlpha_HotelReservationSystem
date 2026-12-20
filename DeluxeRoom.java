/**
 * Deluxe tier hotel room priced at Rs. 3000 per night.
 */
public class DeluxeRoom extends Room {
    private static final long serialVersionUID = 1L;

    public static final String CATEGORY = "Deluxe";
    public static final double PRICE_PER_NIGHT = 3000.0;
    public static final String AMENITIES = "Free Wi-Fi, King Bed, Smart TV, Balcony, Mini Fridge, Rain Shower";

    public DeluxeRoom(int roomNumber) {
        super(roomNumber, CATEGORY, PRICE_PER_NIGHT, AMENITIES);
    }

    @Override
    public String getDescription() {
        return "Spacious room with private balcony, premium bedding, and city views.";
    }
}
