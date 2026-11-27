package util;

import model.Delivery;
import model.Match;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataMapperTest {
    private static String[] matchRow() {
        String[] r = new String[18];
        Arrays.fill(r, "");
        r[0] = "7";
        r[1] = "2016";
        r[4] = "Team A";
        r[5] = "Team B";
        r[10] = "Team A";
        return r;
    }

    private static String[] deliveryRow() {
        String[] r = new String[21];
        Arrays.fill(r, "0");
        r[0] = "7";
        r[2] = "Bat";
        r[3] = "Bowl";
        r[6] = "V Kohli";
        r[8] = "Bumrah";
        r[16] = "2";
        r[17] = "5";
        r[18] = "";
        r[19] = "caught";
        r[20] = "Fielder";
        return r;
    }

    @Test
    void mapsMatchRow() {
        Match m = DataMapper.toMatches(List.<String[]>of(matchRow())).get(0);
        assertEquals(7, m.getId());
        assertEquals(2016, m.getSeason());
        assertEquals("Team A", m.getTeam1());
        assertEquals("Team B", m.getTeam2());
        assertEquals("Team A", m.getWinner());
    }

    @Test
    void mapsDeliveryRow() {
        Delivery d = DataMapper.toDeliveries(List.<String[]>of(deliveryRow())).get(0);
        assertEquals(7, d.getMatchId());
        assertEquals("Bat", d.getBattingTeam());
        assertEquals("Bowl", d.getBowlingTeam());
        assertEquals("V Kohli", d.getBatsmen());
        assertEquals("Bumrah", d.getBowler());
        assertEquals(5, d.getTotalRuns());
        assertEquals(2, d.getExtraRuns());
        assertEquals("caught", d.getDismissalKind());
        assertEquals("Fielder", d.getFielder());
    }

    @Test
    void emptyOrNullInputGivesEmptyList() {
        assertTrue(DataMapper.toMatches(List.of()).isEmpty());
        assertTrue(DataMapper.toMatches(null).isEmpty());
        assertTrue(DataMapper.toDeliveries(List.of()).isEmpty());
        assertTrue(DataMapper.toDeliveries(null).isEmpty());
    }

    @Test
    void shortRowsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> DataMapper.toMatches(List.<String[]>of(new String[]{"1", "2015"})));
        assertThrows(IllegalArgumentException.class, () -> DataMapper.toDeliveries(List.<String[]>of(new String[]{"1"})));
        List<String[]> withNull = new ArrayList<>();
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> DataMapper.toMatches(withNull));
    }

    @Test
    void nonNumericValuesAreRejected() {
        String[] bad = matchRow();
        bad[1] = "abc";
        assertThrows(IllegalArgumentException.class, () -> DataMapper.toMatches(List.<String[]>of(bad)));
        String[] bad2 = deliveryRow();
        bad2[17] = "";
        assertThrows(IllegalArgumentException.class, () -> DataMapper.toDeliveries(List.<String[]>of(bad2)));
    }
}
