/**
 * Standard tier hotel room priced at Rs. 1500 per night.
 */
public class StandardRoom extends Room {
    private static final long serialVersionUID = 1L;

    public static final String CATEGORY = "Standard";
    public static final double PRICE_PER_NIGHT = 1500.0;
    public static final String AMENITIES = "Free Wi-Fi, Queen Bed, AC, Cable TV, Coffee Maker";

    public StandardRoom(int roomNumber) {
        super(roomNumber, CATEGORY, PRICE_PER_NIGHT, AMENITIES);
    }

    @Override
    public String getDescription() {
        return "Cozy, modern room ideal for solo travelers and short business stays.";
    }
}
