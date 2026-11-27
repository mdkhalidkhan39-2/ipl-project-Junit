package service;

import model.Delivery;
import model.Match;
import model.PlayerStat;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static service.TestData.*;

class IPLServiceTest {
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // ===================== matchesPerSeason =====================
    @Nested
    class MatchesPerSeason {
        @Test
        void countsMatchesPerYear() {
            List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2015, "B"), match(3, 2016, "A"));
            assertEquals(Map.of(2015, 2, 2016, 1), IPLService.matchesPerSeason(ms));
        }

        @Test
        void resultIsSortedBySeason() {
            List<Match> ms = List.of(match(1, 2017, "A"), match(2, 2008, "A"), match(3, 2012, "A"));
            assertEquals(List.of(2008, 2012, 2017), new ArrayList<>(IPLService.matchesPerSeason(ms).keySet()));
        }

        @Test
        void singleMatch() {
            assertEquals(Map.of(2010, 1), IPLService.matchesPerSeason(List.of(match(1, 2010, "A"))));
        }

        @Test
        void matchesWithNoResultStillCountAsPlayed() {
            List<Match> ms = List.of(match(1, 2015, ""), match(2, 2015, null));
            assertEquals(Map.of(2015, 2), IPLService.matchesPerSeason(ms));
        }

        @Test
        void nullEmptyAndNullElements() {
            assertTrue(IPLService.matchesPerSeason(null).isEmpty());
            assertTrue(IPLService.matchesPerSeason(List.of()).isEmpty());
            List<Match> withNull = new ArrayList<>();
            withNull.add(null);
            withNull.add(match(1, 2015, "A"));
            assertEquals(Map.of(2015, 1), IPLService.matchesPerSeason(withNull));
        }

        @Test
        void largeInput() {
            List<Match> ms = new ArrayList<>();
            for (int i = 0; i < 10_000; i++) ms.add(match(i, 2008 + i % 10, "A"));
            Map<Integer, Integer> r = IPLService.matchesPerSeason(ms);
            assertEquals(10, r.size());
            assertEquals(1000, r.get(2008));
        }
    }

    // ===================== matchesWonByEachTeam =====================
    @Nested
    class TeamWins {
        @Test
        void countsWinsPerTeam() {
            List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2015, "A"), match(3, 2016, "B"));
            assertEquals(Map.of("A", 2, "B", 1), IPLService.matchesWonByEachTeam(ms));
        }

        @Test
        void ignoresBlankNullAndWhitespaceWinners() {
            List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2015, ""), match(3, 2015, null), match(4, 2015, "   "));
            assertEquals(Map.of("A", 1), IPLService.matchesWonByEachTeam(ms));
        }

        @Test
        void winsAreSummedAcrossSeasons() {
            List<Match> ms = List.of(match(1, 2008, "A"), match(2, 2012, "A"), match(3, 2019, "A"));
            assertEquals(3, IPLService.matchesWonByEachTeam(ms).get("A"));
        }

        @Test
        void teamNamesAreCaseSensitive() {
            Map<String, Integer> r = IPLService.matchesWonByEachTeam(List.of(match(1, 2015, "A"), match(2, 2015, "a")));
            assertEquals(2, r.size());
        }

        @Test
        void allMatchesWithoutResult() {
            assertTrue(IPLService.matchesWonByEachTeam(List.of(match(1, 2015, ""), match(2, 2015, null))).isEmpty());
        }

        @Test
        void nullEmptyAndNullElements() {
            assertTrue(IPLService.matchesWonByEachTeam(null).isEmpty());
            assertTrue(IPLService.matchesWonByEachTeam(List.of()).isEmpty());
            List<Match> withNull = new ArrayList<>();
            withNull.add(null);
            withNull.add(match(1, 2015, "A"));
            assertEquals(Map.of("A", 1), IPLService.matchesWonByEachTeam(withNull));
        }
    }

    // ===================== extra runs 2016 =====================
    @Nested
    class ExtraRuns2016 {
        @Test
        void onlyCountsSeason2016AndGroupsByBowlingTeam() {
            List<Match> ms = List.of(match(1, 2016, "A"), match(2, 2015, "A"));
            List<Delivery> ds = List.of(
                    extras(1, "B", "x", 0, 1, 0, 0, 0, 0),   // 1 wide
                    extras(1, "B", "x", 0, 0, 0, 2, 0, 0),   // 2 byes
                    extras(1, "C", "y", 0, 0, 1, 0, 0, 0),   // 1 no-ball
                    extras(2, "B", "x", 0, 5, 0, 0, 0, 0));  // 2015 - ignored
            assertEquals(Map.of("B", 3, "C", 1), IPLService.extraRunConcededByTeam2016(ms, ds));
        }

        @Test
        void allExtraTypesAreSummed() {
            List<Match> ms = List.of(match(1, 2016, "A"));
            List<Delivery> ds = List.of(extras(1, "B", "x", 4, 1, 1, 1, 1, 5));
            assertEquals(Map.of("B", 9), IPLService.extraRunConcededByTeam2016(ms, ds));
        }

        @Test
        void teamWithZeroExtrasStillAppearsWithZero() {
            List<Match> ms = List.of(match(1, 2016, "A"));
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "bat", 4));
            assertEquals(Map.of("B", 0), IPLService.extraRunConcededByTeam2016(ms, ds));
        }

        @Test
        void deliveryForUnknownMatchIsIgnored() {
            List<Match> ms = List.of(match(1, 2016, "A"));
            List<Delivery> ds = List.of(extras(99, "B", "x", 0, 1, 0, 0, 0, 0));
            assertTrue(IPLService.extraRunConcededByTeam2016(ms, ds).isEmpty());
        }

        @Test
        void blankOrNullBowlingTeamIsIgnored() {
            List<Match> ms = List.of(match(1, 2016, "A"));
            List<Delivery> ds = List.of(extras(1, "", "x", 0, 1, 0, 0, 0, 0), extras(1, null, "x", 0, 1, 0, 0, 0, 0));
            assertTrue(IPLService.extraRunConcededByTeam2016(ms, ds).isEmpty());
        }

        @Test
        void noMatchesIn2016() {
            List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2017, "A"));
            List<Delivery> ds = List.of(extras(1, "B", "x", 0, 1, 0, 0, 0, 0));
            assertTrue(IPLService.extraRunConcededByTeam2016(ms, ds).isEmpty());
        }

        @Test
        void nullEmptyAndNullElements() {
            assertTrue(IPLService.extraRunConcededByTeam2016(null, null).isEmpty());
            assertTrue(IPLService.extraRunConcededByTeam2016(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.extraRunConcededByTeam2016(List.of(match(1, 2016, "A")), null).isEmpty());
            assertTrue(IPLService.extraRunConcededByTeam2016(null, List.of(extras(1, "B", "x", 0, 1, 0, 0, 0, 0))).isEmpty());
            List<Delivery> ds = new ArrayList<>();
            ds.add(null);
            ds.add(extras(1, "B", "x", 0, 2, 0, 0, 0, 0));
            assertEquals(Map.of("B", 2), IPLService.extraRunConcededByTeam2016(List.of(match(1, 2016, "A")), ds));
        }
    }

    // ===================== bowler economy 2015 =====================
    @Nested
    class BowlerEconomy2015 {
        private final List<Match> ms = List.of(match(10, 2015, "A"), match(11, 2016, "A"));

        @Test
        void simpleEconomy() {
            // 6 legal balls, 6 runs -> 6.00
            List<Delivery> ds = new ArrayList<>();
            for (int i = 0; i < 6; i++) ds.add(d(10, "A", "B", "Bowler", "bat", 1));
            assertEquals(6.0, IPLService.lowestEconomyRate2015(ms, ds).get("Bowler"));
        }

        @Test
        void byesLegByesAndPenaltyAreNotChargedToBowler() {
            List<Delivery> ds = List.of(
                    extras(10, "B", "Bowler", 1, 0, 0, 2, 0, 0),   // 1 off bat + 2 byes -> bowler 1
                    extras(10, "B", "Bowler", 0, 0, 0, 0, 3, 0),   // leg byes -> 0
                    extras(10, "B", "Bowler", 0, 0, 0, 0, 0, 5));  // penalty -> 0
            // 3 legal balls, 1 run => 2.00
            assertEquals(2.0, IPLService.lowestEconomyRate2015(ms, ds).get("Bowler"));
        }

        @Test
        void widesAndNoBallsCostRunsButAreNotLegalBalls() {
            List<Delivery> ds = List.of(
                    extras(10, "B", "Bowler", 0, 1, 0, 0, 0, 0),   // wide: +1 run, no ball
                    extras(10, "B", "Bowler", 2, 0, 1, 0, 0, 0),   // no-ball + 2 off bat: +3 runs, no ball
                    d(10, "A", "B", "Bowler", "bat", 2));          // legal: +2 runs, 1 ball
            // 6 runs / 1 ball * 6 = 36.00
            assertEquals(36.0, IPLService.lowestEconomyRate2015(ms, ds).get("Bowler"));
        }

        @Test
        void resultIsRoundedToTwoDecimals() {
            // 1 run in 3 balls -> 2.00 ; 1 run in 7 balls -> 0.857.. -> 0.86
            List<Delivery> ds = new ArrayList<>();
            ds.add(d(10, "A", "B", "Bowler", "bat", 1));
            for (int i = 0; i < 6; i++) ds.add(d(10, "A", "B", "Bowler", "bat", 0));
            assertEquals(0.86, IPLService.lowestEconomyRate2015(ms, ds).get("Bowler"));
        }

        @Test
        void maidenOverGivesZeroEconomy() {
            List<Delivery> ds = new ArrayList<>();
            for (int i = 0; i < 6; i++) ds.add(d(10, "A", "B", "Bowler", "bat", 0));
            assertEquals(0.0, IPLService.lowestEconomyRate2015(ms, ds).get("Bowler"));
        }

        @Test
        void bowlerWithOnlyWidesIsExcludedToAvoidDivisionByZero() {
            List<Delivery> ds = List.of(extras(10, "B", "WideOnly", 0, 1, 0, 0, 0, 0));
            assertFalse(IPLService.lowestEconomyRate2015(ms, ds).containsKey("WideOnly"));
        }

        @Test
        void otherSeasonsAreIgnored() {
            List<Delivery> ds = List.of(d(10, "A", "B", "Bowler", "bat", 1), d(11, "A", "B", "Bowler", "bat", 6));
            assertEquals(6.0, IPLService.lowestEconomyRate2015(ms, ds).get("Bowler"));
        }

        @Test
        void multipleBowlersAreIndependent() {
            List<Delivery> ds = List.of(
                    d(10, "A", "B", "Good", "bat", 1), d(10, "A", "B", "Good", "bat", 1),
                    d(10, "A", "C", "Costly", "bat", 4));
            Map<String, Double> r = IPLService.lowestEconomyRate2015(ms, ds);
            assertEquals(6.0, r.get("Good"));
            assertEquals(24.0, r.get("Costly"));
        }

        @Test
        void printsOnlyThreeBestBowlers() {
            List<Delivery> ds = List.of(
                    d(10, "A", "B", "B1", "x", 1), d(10, "A", "B", "B2", "x", 2),
                    d(10, "A", "B", "B3", "x", 3), d(10, "A", "B", "B4", "x", 4));
            IPLService.lowestEconomyRate2015(ms, ds);
            String out = output.toString();
            assertTrue(out.contains("B1: 6.0") && out.contains("B2: 12.0") && out.contains("B3: 18.0"));
            assertFalse(out.contains("B4"));
        }

        @Test
        void nullBowlerIgnoredAndNullEmptyInputs() {
            assertTrue(IPLService.lowestEconomyRate2015(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.lowestEconomyRate2015(null, null).isEmpty());
            assertTrue(IPLService.lowestEconomyRate2015(ms, List.of(d(10, "A", "B", null, "bat", 1))).isEmpty());
        }
    }

    // ===================== most runs 2015 =====================
    @Nested
    class MostRuns2015 {
        @Test
        void sumsRunsAndIgnoresOtherSeasons() {
            List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2016, "A"));
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Kohli", 4), d(1, "A", "B", "x", "Kohli", 6),
                    d(1, "A", "B", "x", "Dhoni", 1), d(2, "A", "B", "x", "Dhoni", 200));
            Map<String, Integer> r = IPLService.mostRunsIn2015ByBatmen(ms, ds);
            assertEquals(Map.of("Kohli", 10, "Dhoni", 1), r);
            assertEquals("Kohli", r.keySet().iterator().next());
        }

        @Test
        void returnsOnlyTop10InDescendingOrder() {
            List<Match> ms = List.of(match(1, 2015, "A"));
            List<Delivery> ds = new ArrayList<>();
            for (int i = 1; i <= 12; i++) ds.add(d(1, "A", "B", "x", "P" + i, i));
            Map<String, Integer> r = IPLService.mostRunsIn2015ByBatmen(ms, ds);
            assertEquals(10, r.size());
            assertEquals("P12", r.keySet().iterator().next());
            assertFalse(r.containsKey("P1"));
            assertFalse(r.containsKey("P2"));
        }

        @Test
        void tiesAreBrokenAlphabetically() {
            List<Match> ms = List.of(match(1, 2015, "A"));
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Zed", 5), d(1, "A", "B", "x", "Abe", 5));
            assertEquals(List.of("Abe", "Zed"), new ArrayList<>(IPLService.mostRunsIn2015ByBatmen(ms, ds).keySet()));
        }

        @Test
        void emptyAndNullInputs() {
            assertTrue(IPLService.mostRunsIn2015ByBatmen(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.mostRunsIn2015ByBatmen(null, null).isEmpty());
        }
    }

    // ===================== singles =====================
    @Nested
    class Singles2015 {
        private final List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2016, "A"));

        @Test
        void countsOnlySingles() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Kohli", 1), d(1, "A", "B", "x", "Kohli", 1),
                    d(1, "A", "B", "x", "Kohli", 4), d(1, "A", "B", "x", "Dhoni", 2), d(2, "A", "B", "x", "Dhoni", 1));
            assertEquals(Map.of("Kohli", 2), IPLService.mostOnesIn2015(ms, ds));
        }

        @Test
        void emptyAndNull() {
            assertTrue(IPLService.mostOnesIn2015(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.mostOnesIn2015(null, null).isEmpty());
        }

        @Test
        void byTeamFindsTopPlayerPerTeam() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Kohli", 1), d(1, "A", "B", "x", "Kohli", 1),
                    d(1, "A", "B", "x", "Rahul", 1), d(1, "C", "B", "x", "Dhoni", 1), d(2, "C", "B", "x", "Dhoni", 1));
            Map<String, PlayerStat> r = IPLService.mostOnesIn2015ByEachTeam(ms, ds);
            assertEquals(new PlayerStat("Kohli", 2), r.get("A"));
            assertEquals(new PlayerStat("Dhoni", 1), r.get("C"));
            assertTrue(output.toString().contains("A → Kohli → 2"));
        }

        @Test
        void byTeamTieIsBrokenAlphabetically() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Zed", 1), d(1, "A", "B", "x", "Abe", 1));
            assertEquals("Abe", IPLService.mostOnesIn2015ByEachTeam(ms, ds).get("A").player());
        }

        @Test
        void byTeamEmptyAndNull() {
            assertTrue(IPLService.mostOnesIn2015ByEachTeam(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.mostOnesIn2015ByEachTeam(null, null).isEmpty());
        }
    }

    // ===================== Virat Kohli =====================
    @Nested
    class ViratKohli {
        @Test
        void centuryIsRunsInOneMatchNotAcrossMatches() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "V Kohli", 60), d(1, "A", "B", "x", "V Kohli", 40),
                    d(2, "A", "B", "x", "V Kohli", 99), d(3, "A", "B", "x", "V Kohli", 99));
            assertEquals(1, IPLService.ViratCenturiesCount(ds));
        }

        @Test
        void exactly100IsACentury_99IsNot() {
            assertEquals(1, IPLService.ViratCenturiesCount(List.of(d(1, "A", "B", "x", "V Kohli", 100))));
            assertEquals(0, IPLService.ViratCenturiesCount(List.of(d(1, "A", "B", "x", "V Kohli", 99))));
        }

        @Test
        void otherBatsmenAreIgnored() {
            assertEquals(0, IPLService.ViratCenturiesCount(List.of(d(1, "A", "B", "x", "MS Dhoni", 150))));
        }

        @Test
        void multipleCenturies() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "V Kohli", 100), d(2, "A", "B", "x", "V Kohli", 113));
            assertEquals(2, IPLService.ViratCenturiesCount(ds));
        }

        @Test
        void emptyNullAndNullBatsman() {
            assertEquals(0, IPLService.ViratCenturiesCount(List.of()));
            assertEquals(0, IPLService.ViratCenturiesCount(null));
            assertEquals(0, IPLService.ViratCenturiesCount(List.of(d(1, "A", "B", "x", null, 100))));
            assertEquals("0", output.toString().trim().lines().reduce((a, b) -> b).orElse(""));
        }

        @Test
        void bySeasonGroupsCenturies() {
            List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2016, "A"), match(3, 2016, "A"));
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "V Kohli", 100), d(2, "A", "B", "x", "V Kohli", 120),
                    d(3, "A", "B", "x", "V Kohli", 105));
            assertEquals(Map.of(2015, 1, 2016, 2), IPLService.ViratCenturiesCountEachSeason(ms, ds));
        }

        @Test
        void bySeasonIgnoresUnknownMatchAndNonCenturies() {
            List<Match> ms = List.of(match(1, 2015, "A"));
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "V Kohli", 99), d(77, "A", "B", "x", "V Kohli", 150));
            assertTrue(IPLService.ViratCenturiesCountEachSeason(ms, ds).isEmpty());
        }

        @Test
        void bySeasonEmptyAndNull() {
            assertTrue(IPLService.ViratCenturiesCountEachSeason(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.ViratCenturiesCountEachSeason(null, null).isEmpty());
        }
    }

    // ===================== sixes & strike rate =====================
    @Nested
    class SixesAndStrikeRate {
        private final List<Match> ms = List.of(match(1, 2015, "A"), match(2, 2016, "A"));

        @Test
        void countsOnlySixesInSeason() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Dhoni", 6), d(1, "A", "B", "x", "Dhoni", 6),
                    d(1, "A", "B", "x", "Dhoni", 4), d(2, "A", "B", "x", "Dhoni", 6), d(1, "A", "B", "x", "Raina", 6));
            Map<String, Integer> r = IPLService.playerMostSixes2015(ms, ds);
            assertEquals(2, r.get("Dhoni"));
            assertEquals(1, r.get("Raina"));
            assertEquals("Dhoni", r.keySet().iterator().next());
            assertTrue(output.toString().contains("Dhoni :2"));
        }

        @Test
        void sixesEmptyAndNull() {
            assertTrue(IPLService.playerMostSixes2015(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.playerMostSixes2015(null, null).isEmpty());
        }

        @Test
        void strikeRateIsRunsPer100Balls() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "A1", 4), d(1, "A", "B", "x", "A1", 0),
                    d(1, "A", "B", "x", "A1", 0), d(1, "A", "B", "x", "A1", 2));
            assertEquals(150.0, IPLService.highestStrikeRate2015(ms, ds).get("A1"), 1e-9);
            assertTrue(output.toString().contains("A1 :150.00"));
        }

        @Test
        void wideAndNoBallDeliveriesAreNotBallsFaced() {
            Delivery wide = new Delivery(1, "A", "B", "x", "A1", 1, 1, 1, 0, 0, 0, 0, 0, "", "", "");
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "A1", 2), wide);
            assertEquals(200.0, IPLService.highestStrikeRate2015(ms, ds).get("A1"), 1e-9);
        }

        @Test
        void batsmanFacingOnlyWidesIsExcluded() {
            Delivery wide = new Delivery(1, "A", "B", "x", "OnlyWide", 1, 1, 1, 0, 0, 0, 0, 0, "", "", "");
            assertTrue(IPLService.highestStrikeRate2015(ms, List.of(wide)).isEmpty());
        }

        @Test
        void otherSeasonIgnoredAndOrderedDescending() {
            List<Delivery> ds = List.of(d(1, "A", "B", "x", "Slow", 1), d(1, "A", "B", "x", "Fast", 6),
                    d(2, "A", "B", "x", "Other", 6));
            Map<String, Double> r = IPLService.highestStrikeRate2015(ms, ds);
            assertEquals(List.of("Fast", "Slow"), new ArrayList<>(r.keySet()));
        }

        @Test
        void strikeRateEmptyAndNull() {
            assertTrue(IPLService.highestStrikeRate2015(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.highestStrikeRate2015(null, null).isEmpty());
        }
    }

    // ===================== best all rounder 2018 =====================
    @Nested
    class AllRounder2018 {
        private final List<Match> ms = List.of(match(1, 2018, "A"), match(2, 2017, "A"));

        @Test
        void wicketsAreWorth20RunsEach() {
            List<Delivery> ds = List.of(
                    d(1, "T1", "T2", "Bowl", "Bat1", 30),
                    wicket(1, "T2", "T1", "Star", "Bat2", "bowled", ""),
                    d(1, "T1", "T2", "Bowl", "Star", 15));
            // T1 scores: Bat1 = 30, Star = 15 runs + 1 wicket * 20 = 35 -> Star wins
            Map<String, String> r = IPLService.bestAllRounder2018(ms, ds);
            assertEquals("Star", r.get("T1"));
        }

        @Test
        void runOutsDoNotCountAsBowlerWickets() {
            List<Delivery> ds = List.of(d(1, "T1", "T2", "Bowl", "Bat", 10),
                    wicket(1, "T1", "T2", "Bowl", "Bat", "run out", "F"));
            Map<String, String> r = IPLService.bestAllRounder2018(ms, ds);
            assertEquals("Bat", r.get("T1"));
        }

        @Test
        void otherSeasonsIgnored() {
            Map<String, String> r = IPLService.bestAllRounder2018(ms, List.of(d(2, "T1", "T2", "Bowl", "Bat", 99)));
            assertTrue(r.isEmpty());
            assertTrue(output.toString().contains("No delivery data found"));
        }

        @Test
        void tieIsBrokenAlphabetically() {
            List<Delivery> ds = List.of(d(1, "T1", "T2", "x", "Zed", 10), d(1, "T1", "T2", "x", "Abe", 10));
            assertEquals("Abe", IPLService.bestAllRounder2018(ms, ds).get("T1"));
        }

        @Test
        void emptyAndNullInputsPrintMessage() {
            assertTrue(IPLService.bestAllRounder2018(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.bestAllRounder2018(null, null).isEmpty());
            assertTrue(output.toString().contains("No delivery data found for the 2018 season."));
        }
    }

    // ===================== catches 2016 =====================
    @Nested
    class Catches2016 {
        private final List<Match> ms = List.of(match(1, 2016, "A"), match(2, 2015, "A"));

        @Test
        void topFielderPerFieldingTeam() {
            List<Delivery> ds = List.of(
                    wicket(1, "A", "B", "x", "p1", "caught", "Fielder One"),
                    wicket(1, "A", "B", "x", "p2", "caught", "Fielder One"),
                    wicket(1, "A", "B", "x", "p3", "caught", "Fielder Two"),
                    wicket(1, "B", "A", "x", "p4", "caught", "Other"));
            Map<String, PlayerStat> r = IPLService.mostNumberOfCatchesByTeam(ms, ds);
            assertEquals(new PlayerStat("Fielder One", 2), r.get("B"));
            assertEquals(new PlayerStat("Other", 1), r.get("A"));
            assertTrue(output.toString().contains("B → Fielder One → 2"));
        }

        @Test
        void onlyCaughtDismissalsIn2016Count() {
            List<Delivery> ds = List.of(
                    wicket(1, "A", "B", "x", "p1", "run out", "F1"),
                    wicket(1, "A", "B", "x", "p2", "bowled", ""),
                    wicket(2, "A", "B", "x", "p3", "caught", "F2"));
            assertTrue(IPLService.mostNumberOfCatchesByTeam(ms, ds).isEmpty());
        }

        @Test
        void blankFielderIsIgnored() {
            assertTrue(IPLService.mostNumberOfCatchesByTeam(ms,
                    List.of(wicket(1, "A", "B", "x", "p", "caught", ""))).isEmpty());
        }

        @Test
        void emptyAndNull() {
            assertTrue(IPLService.mostNumberOfCatchesByTeam(List.of(), List.of()).isEmpty());
            assertTrue(IPLService.mostNumberOfCatchesByTeam(null, null).isEmpty());
        }
    }
}
