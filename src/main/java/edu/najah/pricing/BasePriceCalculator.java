package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Room;
import edu.najah.model.RoomType;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public class BasePriceCalculator implements PriceCalculator {

    private static final Map<RoomType, BigDecimal> ONE_TIME_ROOM_FEES = new EnumMap<>(RoomType.class);

    static {
        ONE_TIME_ROOM_FEES.put(RoomType.SUITE, new BigDecimal("25"));
    }

    @Override
    public BigDecimal calculateSubtotal(Room room, DateRange dateRange) {
        if (room == null || dateRange == null) {
            throw new IllegalArgumentException("Room and date range are required");
        }
        BigDecimal nights = BigDecimal.valueOf(dateRange.getNights());
        BigDecimal nightlyTotal = room.getPricePerNight().getAmount().multiply(nights);
        BigDecimal oneTimeFee = ONE_TIME_ROOM_FEES.getOrDefault(room.getType(), BigDecimal.ZERO);
        return nightlyTotal.add(oneTimeFee);
    }
}