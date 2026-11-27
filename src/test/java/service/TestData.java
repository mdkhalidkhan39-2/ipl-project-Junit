package service;

import model.Delivery;
import model.Match;

/** Small factory helpers shared by the tests. */
final class TestData {
    private TestData() {
    }

    static Match match(int id, int season, String winner) {
        return new Match(id, season, "Team A", "Team B", winner);
    }

    /** Builder-style delivery: only the fields a test cares about. */
    static Delivery d(int matchId, String batTeam, String bowlTeam, String bowler, String batsman, int batsmanRuns) {
        return new Delivery(matchId, batTeam, bowlTeam, bowler, batsman, batsmanRuns, 0, 0, 0, 0, 0, 0, batsmanRuns, "", "", "");
    }

    /** Delivery with extras: wide, noball, bye, legbye, penalty (extra = sum of them). */
    static Delivery extras(int matchId, String bowlTeam, String bowler, int batsmanRuns,
                           int wide, int noball, int bye, int legbye, int penalty) {
        int extra = wide + noball + bye + legbye + penalty;
        return new Delivery(matchId, "Bat", bowlTeam, bowler, "Batsman", batsmanRuns + extra, extra,
                wide, noball, bye, legbye, penalty, batsmanRuns, "", "", "");
    }

    static Delivery wicket(int matchId, String batTeam, String bowlTeam, String bowler, String batsman,
                           String kind, String fielder) {
        return new Delivery(matchId, batTeam, bowlTeam, bowler, batsman, 0, 0, 0, 0, 0, 0, 0, 0, batsman, kind, fielder);
    }
}
