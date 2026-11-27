package model;

public class Delivery {
    private int matchId;
    private String battingTeam;
    private String bowlingTeam;
    private String bowler;
    private String batsmen;
    private String playerDismissed;
    private String dismissalKind;
    private String fielder;
    private int totalRuns;
    private int extraRuns;
    private int wideRuns;
    private int noBallRuns;
    private int byeRuns;
    private int legbyeRuns;
    private int penaltyRuns;
    private int batsmenRun;


    public Delivery(int matchId, String battingTeam, String bowlingTeam, String bowler, String batsmen, int totalRuns, int extraRuns, int wideRuns, int noBallRuns, int byeRuns, int legbyeRuns, int penaltyRuns, int batsmenRun, String playerDismissed, String dismissalKind, String fielder) {
        this.matchId = matchId;
        this.battingTeam = battingTeam;
        this.bowlingTeam = bowlingTeam;
        this.bowler = bowler;
        this.batsmen = batsmen;
        this.totalRuns = totalRuns;
        this.extraRuns = extraRuns;
        this.wideRuns = wideRuns;
        this.noBallRuns = noBallRuns;
        this.byeRuns = byeRuns;
        this.legbyeRuns = legbyeRuns;
        this.penaltyRuns = penaltyRuns;
        this.batsmenRun = batsmenRun;
        this.playerDismissed = playerDismissed;
        this.dismissalKind = dismissalKind;
        this.fielder = fielder;
    }

    public String getBattingTeam() {
        return battingTeam;
    }

    public String getBowler() {
        return bowler;
    }

    public String getBowlingTeam() {
        return bowlingTeam;
    }

    public String getDismissalKind() {
        return dismissalKind;
    }

    public String getFielder() {
        return fielder;
    }

    public String getPlayerDismissed() {
        return playerDismissed;
    }

    public String getBatsmen() {
        return batsmen;
    }

    public int getExtraRuns() {
        return extraRuns;
    }

    public int getMatchId() {
        return matchId;
    }

    public int getByeRuns() {
        return byeRuns;
    }

    public int getLegbyeRuns() {
        return legbyeRuns;
    }

    public int getNoBallRuns() {
        return noBallRuns;
    }

    public int getPenaltyRuns() {
        return penaltyRuns;
    }

    public int getWideRuns() {
        return wideRuns;
    }

    public int getTotalRuns() {
        return totalRuns;
    }

    public int getBatsmenRun() {
        return batsmenRun;
    }
}