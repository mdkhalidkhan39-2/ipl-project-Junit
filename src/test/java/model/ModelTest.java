package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    @Test
    void matchGetters() {
        Match m = new Match(1, 2015, "A", "B", "A");
        assertEquals(1, m.getId());
        assertEquals(2015, m.getSeason());
        assertEquals("A", m.getTeam1());
        assertEquals("B", m.getTeam2());
        assertEquals("A", m.getWinner());
    }

    @Test
    void deliveryGettersMapEveryConstructorArgument() {
        Delivery d = new Delivery(9, "Bat", "Bowl", "Bowler", "Batsman", 10, 3, 1, 2, 4, 5, 6, 7, "Out", "caught", "Fld");
        assertEquals(9, d.getMatchId());
        assertEquals("Bat", d.getBattingTeam());
        assertEquals("Bowl", d.getBowlingTeam());
        assertEquals("Bowler", d.getBowler());
        assertEquals("Batsman", d.getBatsmen());
        assertEquals(10, d.getTotalRuns());
        assertEquals(3, d.getExtraRuns());
        assertEquals(1, d.getWideRuns());
        assertEquals(2, d.getNoBallRuns());
        assertEquals(4, d.getByeRuns());
        assertEquals(5, d.getLegbyeRuns());
        assertEquals(6, d.getPenaltyRuns());
        assertEquals(7, d.getBatsmenRun());
        assertEquals("Out", d.getPlayerDismissed());
        assertEquals("caught", d.getDismissalKind());
        assertEquals("Fld", d.getFielder());
    }

    @Test
    void playerStatRecord() {
        assertEquals(new PlayerStat("X", 3), new PlayerStat("X", 3));
        assertEquals(3, new PlayerStat("X", 3).value());
    }
}
