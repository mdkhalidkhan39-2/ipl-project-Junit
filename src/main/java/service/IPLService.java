package service;

import model.Delivery;
import model.Match;
import model.PlayerStat;

import java.util.*;

public class IPLService {
    // Find the number of matches played per year.
    public static Map<Integer, Integer> matchesPerSeason(List<Match> matches) {
        Map<Integer, Integer> seasonCount = new TreeMap<>();
        if (matches == null) return seasonCount;
        for (Match m : matches) {
            if (m == null) continue;
            int season = m.getSeason();
            seasonCount.put(season, seasonCount.getOrDefault(season, 0) + 1);
        }
        return seasonCount;
    }

    //    Find the number of matches won by each team across all IPL seasons.
    public static Map<String, Integer> matchesWonByEachTeam(List<Match> matches) {
        Map<String, Integer> teamWins = new HashMap<>();
        if (matches == null) return teamWins;
        for (Match m : matches) {
            if (m == null) continue;
            String teamWon = m.getWinner();
            if (teamWon != null && !teamWon.isBlank()) {
                teamWins.put(teamWon, teamWins.getOrDefault(teamWon, 0) + 1);
            }
        }
        System.out.println(teamWins);
        return teamWins;
    }

    // Extra runs conceded by each bowling team in 2016.
    public static Map<String, Integer> extraRunConcededByTeam2016(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = new HashMap<>();
        Map<String, Integer> runConceded = new HashMap<>();
        if (matches == null) matches = Collections.emptyList();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Match m : matches) {
            if (m != null) matchSeason.put(m.getId(), m.getSeason());
        }

        for (Delivery d : deliveries) {
            if (d == null) continue;
            int matchId = d.getMatchId();
            String bowlingTeam = d.getBowlingTeam();
            int extraRuns = d.getExtraRuns();
            if (matchSeason.containsKey(matchId) && matchSeason.get(matchId) == 2016
                    && bowlingTeam != null && !bowlingTeam.isBlank()) {
                runConceded.put(bowlingTeam, runConceded.getOrDefault(bowlingTeam, 0) + extraRuns);
            }
        }
        System.out.println(runConceded);
        return runConceded;
    }

    // Find bowlers with the lowest economy rate in IPL 2015.
    public static Map<String, Double> lowestEconomyRate2015(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = new HashMap<>();
        Map<String, Integer> bowlersRun = new HashMap<>();
        Map<String, Integer> bowlersBall = new HashMap<>();
        Map<String, Double> economyRate = new HashMap<>();
        if (matches == null) matches = Collections.emptyList();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Match m : matches) {
            if (m != null) matchSeason.put(m.getId(), m.getSeason());
        }

        for (Delivery d : deliveries) {
            if (d == null) continue;
            String bowler = d.getBowler();
            int matchId = d.getMatchId();
            int totalRuns = d.getTotalRuns();
            int byeRuns = d.getByeRuns();
            int legbyeRuns = d.getLegbyeRuns();
            int penaltyRuns = d.getPenaltyRuns();
            int wideRuns = d.getWideRuns();
            int noBallRuns = d.getNoBallRuns();
            int runConceded = totalRuns - byeRuns - legbyeRuns - penaltyRuns;

            if (bowler != null && matchSeason.containsKey(matchId) && matchSeason.get(matchId) == 2015) {
                if (wideRuns == 0 && noBallRuns == 0) {
                    bowlersBall.put(bowler, bowlersBall.getOrDefault(bowler, 0) + 1);
                }
                bowlersRun.put(bowler, bowlersRun.getOrDefault(bowler, 0) + runConceded);
            }
        }

        for (Map.Entry<String, Integer> entry : bowlersRun.entrySet()) {
            String bowler = entry.getKey();
            int runs = entry.getValue();
            int balls = bowlersBall.getOrDefault(bowler, 0);
            if (balls > 0) {
                double economy = (runs * 6.0) / balls;
                economyRate.put(bowler, Double.parseDouble(String.format(Locale.US, "%.2f", economy)));
            }
        }

        List<Map.Entry<String, Double>> list = new ArrayList<>(economyRate.entrySet());
        list.sort(Map.Entry.comparingByValue());
        for (int i = 0; i < 3 && i < list.size(); i++) {
            System.out.println(list.get(i).getKey() + ": " + list.get(i).getValue());
        }
        return economyRate;
    }

    // ---------- helpers ----------

    private static Map<Integer, Integer> seasonById(List<Match> matches) {
        Map<Integer, Integer> matchSeason = new HashMap<>();
        if (matches == null) return matchSeason;
        for (Match m : matches) {
            if (m != null) matchSeason.put(m.getId(), m.getSeason());
        }
        return matchSeason;
    }

    private static boolean inSeason(Map<Integer, Integer> matchSeason, int matchId, int season) {
        Integer s = matchSeason.get(matchId);
        return s != null && s == season;
    }

    private static <K extends Comparable<K>, V extends Comparable<V>> Map<K, V> topNDescending(Map<K, V> source, int n) {
        List<Map.Entry<K, V>> list = new ArrayList<>(source.entrySet());
        // highest value first, ties broken alphabetically so the result is deterministic
        list.sort(Map.Entry.<K, V>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));
        Map<K, V> result = new LinkedHashMap<>();
        for (int i = 0; i < n && i < list.size(); i++) {
            result.put(list.get(i).getKey(), list.get(i).getValue());
        }
        return result;
    }

    private static Map<String, PlayerStat> topPlayerPerTeam(Map<String, Map<String, Integer>> teamPlayerCounts) {
        Map<String, PlayerStat> result = new TreeMap<>();
        for (Map.Entry<String, Map<String, Integer>> teamEntry : teamPlayerCounts.entrySet()) {
            String top = "";
            int max = 0;
            for (Map.Entry<String, Integer> p : teamEntry.getValue().entrySet()) {
                if (p.getValue() > max || (p.getValue() == max && max > 0 && p.getKey().compareTo(top) < 0)) {
                    max = p.getValue();
                    top = p.getKey();
                }
            }
            result.put(teamEntry.getKey(), new PlayerStat(top, max));
        }
        return result;
    }

    // Most number of runs in 2015 batsmen (top 10, highest first)
    public static Map<String, Integer> mostRunsIn2015ByBatmen(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = seasonById(matches);
        Map<String, Integer> batsmanRuns = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || d.getBatsmen() == null) continue;
            if (inSeason(matchSeason, d.getMatchId(), 2015)) {
                batsmanRuns.merge(d.getBatsmen(), d.getBatsmenRun(), Integer::sum);
            }
        }

        Map<String, Integer> top = topNDescending(batsmanRuns, 10);
        for (Map.Entry<String, Integer> e : top.entrySet()) {
            System.out.println(e + " :" + e.getValue());
        }
        return top;
    }

    // Number of single runs hit by each batsman in 2015
    public static Map<String, Integer> mostOnesIn2015(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> seasonMatch = seasonById(matches);
        Map<String, Integer> batsmenMostOne = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || d.getBatsmen() == null) continue;
            if (inSeason(seasonMatch, d.getMatchId(), 2015) && d.getBatsmenRun() == 1) {
                batsmenMostOne.merge(d.getBatsmen(), 1, Integer::sum);
            }
        }
        System.out.println(batsmenMostOne);
        return batsmenMostOne;
    }

    // Number of centuries (100+ runs in a match) scored by Virat Kohli
    public static int ViratCenturiesCount(List<Delivery> deliveries) {
        int century = 0;
        Map<Integer, Integer> viratRuns = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d != null && "V Kohli".equals(d.getBatsmen())) {
                viratRuns.merge(d.getMatchId(), d.getBatsmenRun(), Integer::sum);
            }
        }
        for (int runs : viratRuns.values()) {
            if (runs >= 100) century++;
        }
        System.out.println(century);
        return century;
    }

    // For each season, count how many times Virat Kohli scored a century.
    public static Map<Integer, Integer> ViratCenturiesCountEachSeason(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = seasonById(matches);
        Map<Integer, Integer> viratRunsPerMatch = new HashMap<>();
        Map<Integer, Integer> centuryCountBySeason = new TreeMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d != null && "V Kohli".equals(d.getBatsmen())) {
                viratRunsPerMatch.merge(d.getMatchId(), d.getBatsmenRun(), Integer::sum);
            }
        }

        for (Map.Entry<Integer, Integer> entry : viratRunsPerMatch.entrySet()) {
            Integer season = matchSeason.get(entry.getKey());
            if (season != null && entry.getValue() >= 100) {
                centuryCountBySeason.merge(season, 1, Integer::sum);
            }
        }
        System.out.println(centuryCountBySeason);
        return centuryCountBySeason;
    }

    // The batsman with the most single runs in 2015, for each batting team.
    public static Map<String, PlayerStat> mostOnesIn2015ByEachTeam(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> seasonMatch = seasonById(matches);
        Map<String, Map<String, Integer>> teamBatsmenSingles = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || d.getBattingTeam() == null || d.getBatsmen() == null) continue;
            if (inSeason(seasonMatch, d.getMatchId(), 2015) && d.getBatsmenRun() == 1) {
                teamBatsmenSingles.computeIfAbsent(d.getBattingTeam(), k -> new HashMap<>())
                        .merge(d.getBatsmen(), 1, Integer::sum);
            }
        }

        Map<String, PlayerStat> result = topPlayerPerTeam(teamBatsmenSingles);
        result.forEach((team, st) -> System.out.println(team + " → " + st.player() + " → " + st.value()));
        return result;
    }

    // The players who hit the most sixes in season 2015 (top 10)
    public static Map<String, Integer> playerMostSixes2015(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = seasonById(matches);
        Map<String, Integer> batsmenMostSixes = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || d.getBatsmen() == null) continue;
            if (inSeason(matchSeason, d.getMatchId(), 2015) && d.getBatsmenRun() == 6) {
                batsmenMostSixes.merge(d.getBatsmen(), 1, Integer::sum);
            }
        }

        Map<String, Integer> top = topNDescending(batsmenMostSixes, 10);
        top.forEach((k, v) -> System.out.println(k + " :" + v));
        return top;
    }

    // Highest strike rate in 2015 (top 10). Wides and no-balls are not counted as balls faced.
    public static Map<String, Double> highestStrikeRate2015(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = seasonById(matches);
        Map<String, Integer> batsmenRuns = new HashMap<>();
        Map<String, Integer> batsmenBalls = new HashMap<>();
        Map<String, Double> batsmenStrikeRate = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || d.getBatsmen() == null) continue;
            if (inSeason(matchSeason, d.getMatchId(), 2015)) {
                batsmenRuns.merge(d.getBatsmen(), d.getBatsmenRun(), Integer::sum);
                if (d.getWideRuns() == 0 && d.getNoBallRuns() == 0) {
                    batsmenBalls.merge(d.getBatsmen(), 1, Integer::sum);
                }
            }
        }

        for (Map.Entry<String, Integer> e : batsmenRuns.entrySet()) {
            int balls = batsmenBalls.getOrDefault(e.getKey(), 0);
            if (balls > 0) {
                batsmenStrikeRate.put(e.getKey(), (e.getValue() * 100.0) / balls);
            }
        }

        Map<String, Double> top = topNDescending(batsmenStrikeRate, 10);
        top.forEach((k, v) -> System.out.println(k + " :" + String.format(Locale.US, "%.2f", v)));
        return top;
    }

    // Best all-rounder for each team in 2018: score = runs + 20 * wickets.
    public static Map<String, String> bestAllRounder2018(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> matchSeason = seasonById(matches);
        Map<String, Map<String, Integer>> teamBatsmenRuns = new HashMap<>();
        Map<String, Map<String, Integer>> teamBowlerWickets = new HashMap<>();
        Set<String> bowlerDismissals = Set.of("caught", "bowled", "lbw", "stumped", "caught and bowled", "hit wicket");
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || !inSeason(matchSeason, d.getMatchId(), 2018)) continue;

            if (d.getBattingTeam() != null && d.getBatsmen() != null) {
                teamBatsmenRuns.computeIfAbsent(d.getBattingTeam(), k -> new HashMap<>())
                        .merge(d.getBatsmen(), d.getBatsmenRun(), Integer::sum);
            }
            if (d.getDismissalKind() != null && bowlerDismissals.contains(d.getDismissalKind())
                    && d.getBowlingTeam() != null && d.getBowler() != null) {
                teamBowlerWickets.computeIfAbsent(d.getBowlingTeam(), k -> new HashMap<>())
                        .merge(d.getBowler(), 1, Integer::sum);
            }
        }

        Map<String, String> bestAllRounderByTeam = new TreeMap<>();
        if (teamBatsmenRuns.isEmpty() && teamBowlerWickets.isEmpty()) {
            System.out.println("No delivery data found for the 2018 season.");
            return bestAllRounderByTeam;
        }

        Set<String> allTeams = new TreeSet<>(teamBatsmenRuns.keySet());
        allTeams.addAll(teamBowlerWickets.keySet());

        for (String team : allTeams) {
            Map<String, Integer> batsmenMap = teamBatsmenRuns.getOrDefault(team, Map.of());
            Map<String, Integer> bowlerMap = teamBowlerWickets.getOrDefault(team, Map.of());
            Set<String> allPlayers = new TreeSet<>(batsmenMap.keySet());
            allPlayers.addAll(bowlerMap.keySet());

            String bestPlayer = "N/A";
            int maxScore = -1;
            for (String player : allPlayers) {
                int score = batsmenMap.getOrDefault(player, 0) + bowlerMap.getOrDefault(player, 0) * 20;
                if (score > maxScore) {
                    maxScore = score;
                    bestPlayer = player;
                }
            }
            bestAllRounderByTeam.put(team, bestPlayer);
            System.out.println(team + " → " + bestPlayer + " | Score: " + maxScore);
        }
        return bestAllRounderByTeam;
    }

    // Player with the most catches in 2016, for each fielding (bowling) team
    public static Map<String, PlayerStat> mostNumberOfCatchesByTeam(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Integer> seasonMatch = seasonById(matches);
        Map<String, Map<String, Integer>> teamCatches = new HashMap<>();
        if (deliveries == null) deliveries = Collections.emptyList();

        for (Delivery d : deliveries) {
            if (d == null || d.getBowlingTeam() == null || d.getFielder() == null || d.getFielder().isBlank()) continue;
            if (inSeason(seasonMatch, d.getMatchId(), 2016) && "caught".equals(d.getDismissalKind())) {
                teamCatches.computeIfAbsent(d.getBowlingTeam(), k -> new HashMap<>())
                        .merge(d.getFielder(), 1, Integer::sum);
            }
        }

        Map<String, PlayerStat> result = topPlayerPerTeam(teamCatches);
        result.forEach((team, st) -> System.out.println(team + " → " + st.player() + " → " + st.value()));
        return result;
    }
}
