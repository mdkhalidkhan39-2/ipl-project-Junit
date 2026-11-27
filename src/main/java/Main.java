import service.IPLService;
import util.CSVReader;
import util.DataMapper;
import model.Match;
import model.Delivery;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        CSVReader csvReader = new CSVReader();

        String matchesPath = "Data/matches.csv";
        String deliveriesPath = "Data/deliveries.csv";

        List<String[]> matches = csvReader.readFile(matchesPath);
        List<String[]> deliveries = csvReader.readFile(deliveriesPath);

        // Convert CSV rows into Match objects
        List<Match> matchObjects = DataMapper.toMatches(matches);
        List<Delivery> deliveryObjects = DataMapper.toDeliveries(deliveries);

//        System.out.println("Matches records: " + matchObjects.size());
//        System.out.println("Deliveries records: " + deliveries.size());

        // Test object creation
//        System.out.println("First match winner: " +
//                matchObjects.get(0).getWinner());

        // Number of matches played per season
//        IPLService.matchesPerSeason(matchObjects);

        // Number of matches won by each team across all seasons.
//        IPLService.matchesWonByEachTeam(matchObjects);

        // Extra runs conceded by each bowling team in 2016.
//        IPLService.extraRunConcededByTeam2016(matchObjects,deliveryObjects);

        // Top economical bowlers in IPL 2015.
//        IPLService.lowestEconomyRate2015(matchObjects, deliveryObjects);

        // Most number of runs in 2015 batmens
//        IPLService.mostRunsIn2015ByBatmen(matchObjects, deliveryObjects);

        // Find the player who hits most number of single runs in 2015.
//        IPLService.mostOnesIn2015(matchObjects, deliveryObjects);

        // Virat Kohli century count overall.
//        IPLService.ViratCenturiesCount(deliveryObjects);

        // Virat Kohli centuries by season.
//        IPLService.ViratCenturiesCountEachSeason(matchObjects, deliveryObjects);

//        IPLService.ViratCenturiesCountEachSeason(matchObjects, deliveryObjects);

        // Find the player who hits most number of single runs in 2015 by team.
//        IPLService.mostOnesIn2015ByEachTeam(matchObjects, deliveryObjects);

        //    The player who most hit sixes in season 2015
//        IPLService.playerMostSixes2015(matchObjects, deliveryObjects);


//        The player with highest strike rate  in a year?
//        IPLService.highestStrikeRate2015(matchObjects, deliveryObjects);

        //   The player with highest strike rate  in a year by team?
//        IPLService.highestStrikeRate2015ByTeam(matchObjects, deliveryObjects);

        // Find the best all round for each team of 2018 season?
//        IPLService.bestAllRounder2018(matchObjects, deliveryObjects);

        // find batting average
//        IPLService.bestAllRounder2018(matchObjects,;

        // most number of catches by each team
        IPLService.mostNumberOfCatchesByTeam(matchObjects,deliveryObjects);


    }
}