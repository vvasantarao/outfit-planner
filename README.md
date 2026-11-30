# Outfit Planner

A Java command-line tool that plans a week of outfits from the weather forecast, my laundry day and my clothes.

## The Problem

Right now I decide what to wear each morning by checking the weather and digging through whatever is clean. That is rushed, and it often leaves me with the wrong clothes for the day or a laundry pile full of items I needed.

Outfit Planner aims to suggest an outfit for each day of the week using only clothes that will be clean, and to warn me when something I need, such as a rain jacket, isn't available.

## How It Works

![System flowchart](docs/system-diagram.png)

1. The program loads settings from `data/config.json` and clothes from `data/wardrobe.json`.
2. It gets a 7-day forecast from Open-Meteo. If that fails, you can type the forecast in.
3. It goes through the days in order. On the next laundry day, all clothes become clean.
4. For each day, it picks a clean top, bottom and, if needed, jacket. Worn tops and bottoms become dirty for later days. Jackets stay clean.
5. It prints the plan, with warnings for missing or poorly matched clothes.
6. A normal run is a preview. Running with `wear` saves today's changes only.

### How outfits are chosen

Temperatures are in °F. A rounded daily high of 65° or more prefers warmth 1, 45–64° prefers warmth 2, and below 45° prefers warmth 3. If the preferred warmth isn't clean, the closest clean item is used.

At a 50% or higher chance of precipitation (shown as "rain"), a clean waterproof jacket is chosen. Below 55°, a jacket is added if one is clean. If no waterproof choice applies or is available, the warmest clean jacket is used on days below 55°.

Lines starting with `!` are warnings: no clean top or bottom, a top or bottom two warmth levels from the preferred one, no waterproof jacket on a rainy day, or no jacket on a cold day. If the warning is for a top or bottom and the item with the preferred warmth is dirty, the warning names it as one that won't be clean in time.

## Tech Stack

- **Language:** Java 17+
- **Libraries:** Gson for JSON, plus Java's built-in `HttpClient` and `java.time`
- **Testing:** JUnit 4
- **External data:** [Open-Meteo forecast API](https://open-meteo.com/) (no API key needed)
- **Tools:** Maven, Git, GitHub, `curl` and Graphviz (for the diagram)
- **Data storage:** JSON files, with no database

## Setup

You need Git, Java 17 or higher and Maven. On a Mac with [Homebrew](https://brew.sh/), this installs Git and Maven, along with Java for Maven:

```bash
brew install git maven
```

On other systems, install Git, a Java Development Kit (17 or higher) and Maven. Check that Maven works and reports Java 17 or higher:

```bash
mvn -version
```

Clone the project and enter its folder:

```bash
git clone https://github.com/vvasantarao/outfit-planner.git
cd outfit-planner
```

Run all commands from this folder. The first Maven runs need an internet connection to download what they need.

Run the tests:

```bash
mvn test
```

Preview the week:

```bash
mvn -q compile exec:java
```

A preview does not change your data files.

### Recording what you wear

To record that you're wearing today's outfit, run this once that day:

```bash
mvn -q compile exec:java -Dexec.args=wear
```

This marks today's top and bottom dirty in `data/wardrobe.json`. If today is laundry day, it first marks everything clean, assuming the wash is done. If you don't run `wear` on laundry day, the saved wardrobe is not updated for that wash.

To undo all uncommitted changes to the wardrobe file:

```bash
git restore data/wardrobe.json
```

## Example

### Input

`data/config.json` sets the laundry day (a full day name) and location. The sample location is Indianapolis.

```json
{
  "laundryDay": "WEDNESDAY",
  "latitude": 39.77,
  "longitude": -86.16
}
```

`data/wardrobe.json` lists your clothes. `category` is `TOP`, `BOTTOM` or `JACKET`, and `warmth` runs from 1 (light) to 3 (warm). This is one entry from the list:

```json
{"name": "Rain jacket", "category": "JACKET", "warmth": 1, "waterproof": true, "clean": true}
```

### Output

This output used the full sample wardrobe. Your forecast and outfits may differ.

```
Weekly outfit plan (next laundry day: Wed Dec 2)
Sun Nov 29: 49/39°F, 100% rain: Long-sleeve shirt, Jeans, Rain jacket
Mon Nov 30: 44/36°F, 69% rain: T-shirt, Sweatpants, Rain jacket
  ! T-shirt: poor match for this temperature (won't be clean in time: Sweater)
Tue Dec 1: 43/36°F, 0% rain: Shorts, Winter coat
  ! no clean top (won't be clean in time: Sweater)
  ! Shorts: poor match for this temperature (won't be clean in time: Sweatpants)
Wed Dec 2 [laundry day]: 56/40°F, 0% rain: Long-sleeve shirt, Jeans
Thu Dec 3: 59/48°F, 7% rain: Sweater, Sweatpants
Fri Dec 4: 56/51°F, 89% rain: T-shirt, Shorts, Rain jacket
Sat Dec 5: 56/45°F, 35% rain: no clean clothes
  ! no clean top (won't be clean in time: Long-sleeve shirt)
  ! no clean bottom (won't be clean in time: Jeans)
```

### Without a weather connection

If the forecast can't be fetched, you can type up to seven days, starting with today. Enter the high, low and rain chance on one line. Press Enter on an empty line to finish. For example:

```
Could not get the forecast: java.net.ConnectException
Type each day's forecast as: high low rain-chance (for example: 50 40 80)
Temperatures are in °F. Press Enter on an empty line to finish.
2026-11-29: 50 40 80
2026-11-30: 70 55 0
2026-12-01:
```

The program then prints a plan for the days you entered. If you enter no days, it exits without making a plan.

## Project Structure

```
outfit-planner/
├── src/main/java/   program code
├── src/test/java/   tests
├── data/            sample wardrobe and settings
├── docs/            system diagram
├── pom.xml          Maven build file
└── README.md
```

## Changes From the Original Plan

- A normal run only previews the week. Saving requires `wear`, so planned outfits aren't recorded as worn.
- Jackets stay clean after wearing, so one wear doesn't rule them out until laundry day.
- The temperature-unit setting was dropped. Temperatures are in °F.
- Maven was chosen as the build tool.

## Roadmap

### MVP

- [x] Set up the Maven project
- [x] Fetch the forecast from Open-Meteo
- [x] Parse the forecast
- [x] Load the wardrobe from a file
- [x] Add settings and laundry-day logic
- [x] Track clean and dirty clothes
- [x] Match outfits to the weather
- [x] Print the weekly plan
- [x] Add warnings, error handling and a typed-in forecast
- [x] Finish the documentation and test from a fresh clone

### Schedule (after the MVP)

- [ ] Track how often each item is worn and avoid repeats
- [ ] Add and remove clothes from the command line
- [ ] Suggest outfits by occasion
- [x] Warn when a needed item won't be clean in time

## Eisenhower Matrix

This is the original plan. See the changes listed above.

|               | Urgent | Not Urgent |
|---------------|--------|------------|
| **Important** | **Do (MVP):** load clothing list; fetch forecast; track laundry day and clean/dirty status; print daily outfit plan from clean items | **Schedule (V2.0+):** wear tracking; add/remove clothes from the CLI; outfits by occasion; reminders when an item won't be clean in time |
| **Not Important** | **Delegate (use a library):** Gson for JSON; `HttpClient` for requests; library for reading/writing data files; `java.time` for dates | **Delete (cut it):** graphical or mobile app; photos or visual closet; AI style recommendations; online shopping suggestions |

## Demo

Video walkthrough: https://app.screencastify.com/watch/ePF8r07I9ROgEzrd1alo