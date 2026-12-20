/**
 * Suite tier hotel room priced at Rs. 6000 per night.
 */
public class SuiteRoom extends Room {
    private static final long serialVersionUID = 1L;

    public static final String CATEGORY = "Suite";
    public static final double PRICE_PER_NIGHT = 6000.0;
    public static final String AMENITIES = "High-Speed Wi-Fi, Master King Bed, Living Lounge, Jacuzzi, Sea View, Breakfast";

    public SuiteRoom(int roomNumber) {
        super(roomNumber, CATEGORY, PRICE_PER_NIGHT, AMENITIES);
    }

    @Override
    public String getDescription() {
        return "Luxury suite featuring a private lounge, jacuzzi, and complimentary breakfast.";
    }
}
