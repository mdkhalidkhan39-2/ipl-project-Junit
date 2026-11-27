package util;

import model.Delivery;
import model.Match;

import java.util.ArrayList;
import java.util.List;

/** Converts raw CSV rows into model objects. Throws IllegalArgumentException for malformed rows. */
public class DataMapper {
    private static final int MATCH_MIN_COLUMNS = 11;
    private static final int DELIVERY_MIN_COLUMNS = 21;

    public static List<Match> toMatches(List<String[]> rows) {
        List<Match> matches = new ArrayList<>();
        if (rows == null) return matches;
        for (String[] row : rows) {
            if (row == null || row.length < MATCH_MIN_COLUMNS) {
                throw new IllegalArgumentException("Match row must have at least " + MATCH_MIN_COLUMNS + " columns");
            }
            try {
                matches.add(new Match(Integer.parseInt(row[0].trim()), Integer.parseInt(row[1].trim()),
                        row[4], row[5], row[10]));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number in match row: " + e.getMessage(), e);
            }
        }
        return matches;
    }

    public static List<Delivery> toDeliveries(List<String[]> rows) {
        List<Delivery> deliveries = new ArrayList<>();
        if (rows == null) return deliveries;
        for (String[] row : rows) {
            if (row == null || row.length < DELIVERY_MIN_COLUMNS) {
                throw new IllegalArgumentException("Delivery row must have at least " + DELIVERY_MIN_COLUMNS + " columns");
            }
            try {
                deliveries.add(new Delivery(
                        Integer.parseInt(row[0].trim()), row[2], row[3], row[8], row[6],
                        Integer.parseInt(row[17].trim()), Integer.parseInt(row[16].trim()),
                        Integer.parseInt(row[10].trim()), Integer.parseInt(row[13].trim()),
                        Integer.parseInt(row[11].trim()), Integer.parseInt(row[12].trim()),
                        Integer.parseInt(row[14].trim()), Integer.parseInt(row[15].trim()),
                        row[18], row[19], row[20]));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number in delivery row: " + e.getMessage(), e);
            }
        }
        return deliveries;
    }
}
