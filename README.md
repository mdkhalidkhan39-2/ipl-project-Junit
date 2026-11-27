# IPL Data Analysis with JUnit

A Java project that analyses IPL (Indian Premier League) match and ball-by-ball delivery data, with a full JUnit 5 test suite covering every analysis method, edge cases, and invalid input.

No Maven or Gradle needed. Plain Java plus a bundled JUnit jar.

## Features

All analyses live in `IPLService`:

| Method | What it computes |
|---|---|
| `matchesPerSeason` | Number of matches played in each season |
| `matchesWonByEachTeam` | Total wins per team across all seasons |
| `extraRunConcededByTeam2016` | Extra runs conceded by each bowling team in 2016 |
| `lowestEconomyRate2015` | Bowler economy rates in 2015 |
| `mostRunsIn2015ByBatmen` | Top 10 run scorers in 2015 |
| `mostOnesIn2015` | Number of singles hit by each batsman in 2015 |
| `mostOnesIn2015ByEachTeam` | Top singles hitter for each team in 2015 |
| `playerMostSixes2015` | Top 10 six hitters in 2015 |
| `highestStrikeRate2015` | Top 10 strike rates in 2015 |
| `ViratCenturiesCount` | Number of centuries scored by V Kohli |
| `ViratCenturiesCountEachSeason` | V Kohli centuries grouped by season |
| `bestAllRounder2018` | Best all-rounder per team in 2018 (runs + 20 × wickets) |
| `mostNumberOfCatchesByTeam` | Top fielder by catches for each team in 2016 |

Each method prints its result and also returns it, so it can be tested.

### Calculation notes
- **Bowler economy** = runs conceded × 6 / legal balls. Byes, leg byes and penalty runs are not charged to the bowler. Wides and no-balls cost runs but don't count as legal balls.
- **Strike rate** = runs × 100 / balls faced. Wides and no-balls are not counted as balls faced.
- **Century** = 100 or more runs by a batsman in a single match.
- **Ties** in rankings are broken alphabetically, so results are the same on every run.

## Project structure

```
IPL_Project/
├── Data/
│   ├── matches.csv
│   └── deliveries.csv
├── lib/
│   └── junit-platform-console-standalone.jar
├── src/
│   ├── main/java/
│   │   ├── Main.java               # entry point
│   │   ├── model/                  # Match, Delivery, PlayerStat
│   │   ├── service/IPLService.java # all analysis methods
│   │   └── util/                   # CSVReader, DataMapper
│   └── test/java/
│       ├── service/                # IPLServiceTest, TestData
│       ├── util/                   # CSVReaderTest, DataMapperTest
│       └── model/                  # ModelTest
├── run_tests.sh
└── run_tests.bat
```

## Requirements

- JDK 17 or newer

## Running the tests

**Command line**

```bash
./run_tests.sh        # Linux / macOS
run_tests.bat         # Windows
```

This compiles the project and runs all tests with the bundled JUnit jar.

**IntelliJ IDEA**

1. Open the project folder.
2. Go to *File → Project Structure → Libraries → + → Java* and select `lib/junit-platform-console-standalone.jar`. Mark `src/main/java` as *Sources* and `src/test/java` as *Tests* if they aren't already.
3. Right-click `src/test/java` and choose *Run 'All Tests'*.

## Running the application

The app reads the CSV files from `Data/`, so run it from the project root.

```bash
mkdir -p out/main
javac -d out/main $(find src/main -name '*.java')
java -cp out/main Main
```

`Main.java` has one analysis enabled. To run a different one, uncomment its line in `main`.

## Test coverage

The test suite covers:

- **Match counts**: per-season totals, ordering, a single match, matches with no result, 10,000 matches
- **Team-wise wins**: wins summed across seasons, blank/null winners, case-sensitive team names
- **Extra runs**: all five extra types, only 2016 counted, unknown match IDs, null bowling team
- **Bowler economy**: bye/leg-bye/penalty handling, wides and no-balls, maiden overs, rounding, division by zero
- **Custom scenarios**: Kohli centuries (99 vs 100 runs), strike rate, sixes, singles, catches, all-rounder score
- **Invalid and empty input**: null lists, empty lists, null elements, malformed CSV rows, missing files
- **Edge cases**: ties, empty files, header-only files, non-numeric values

## Tech

Java · JUnit 5
