# Outfit Planner

A Java command-line tool that plans my outfits for the week based on the weather forecast and my laundry schedule.

## Project Goal

Right now I decide what to wear each morning by checking the weather and digging through whatever is clean. That is rushed, and it often leaves me with the wrong clothes for the day or a laundry pile full of items I needed.

Outfit Planner pulls the upcoming forecast, combines it with my laundry day and a list of my clothes, and suggests an outfit for each day of the week. It tracks which items are clean or dirty so it only recommends what will actually be available, and it flags days when I'll need something (like a rain jacket) that is in the wash.

## MVP Scope

The MVP (the "Do" quadrant) includes:

1. Load the clothing list from a file (name, category, warmth level, waterproof yes/no).
2. Fetch the multi-day forecast (high/low temperature, rain chance) from the Open-Meteo API.
3. Store the laundry day and mark each item clean or dirty.
4. Generate and print a daily outfit plan using only clean items that match the forecast.

Also in the MVP: a fallback to manually typed forecast values if the API is unreachable, and a warning when no clean item fits a day's weather.

Example output:

```
Mon: 52°F, rain: long-sleeve shirt, jeans, rain jacket
```

## Future Plans (V2.0+)

- Track how often each item is worn and avoid repeats.
- Add or remove clothes from the command line (no manual file editing).
- Suggest outfits by occasion (work, casual, formal).
- Remind me when a needed item won't be clean in time.

## Eisenhower Matrix

|               | Urgent | Not Urgent |
|---------------|--------|------------|
| **Important** | **Do (MVP):** load clothing list; fetch forecast; track laundry day and clean/dirty status; print daily outfit plan from clean items | **Schedule (V2.0+):** wear tracking; add/remove clothes from the CLI; outfits by occasion; reminders when an item won't be clean in time |
| **Not Important** | **Delegate (use a library):** Gson for JSON; `HttpClient` for requests; library for reading/writing data files; `java.time` for dates | **Delete (cut it):** graphical or mobile app; photos or visual closet; AI style recommendations; online shopping suggestions |

## System Diagram

![System flowchart](docs/system-diagram.png)

The program loads `config.json` and `wardrobe.json`, fetches the forecast (with a typed-in fallback if the API is unreachable), works out the wash days, then loops over each day of the week to pick a clean outfit. It saves the updated clean/dirty status and prints the weekly plan.

## Tech Stack

- **Language:** Java (command-line application)
- **HTTP:** `java.net.http.HttpClient` (built into Java 11+)
- **JSON:** Gson, for the weather response and the wardrobe/config files
- **Dates:** `java.time` for dates and laundry-day logic
- **Build:** Maven, to manage the Gson dependency
- **Data storage:** plain JSON files, no database
  - `wardrobe.json`: each item's name, category, warmth level, waterproof flag, and clean/dirty status
  - `config.json`: laundry day and latitude/longitude
- **External data:** [Open-Meteo forecast API](https://open-meteo.com/) (free, no API key)
- **Tools:** `curl` to test the API, Git and GitHub for version control
- **Testing:** JUnit 4

## Project Structure

```
outfit-planner/
├── src/        Java source code, with tests in src/test/java
├── docs/       system diagram
├── data/       sample wardrobe.json and config.json
├── README.md
└── .gitignore
```

## Usage

Requires Java 17+, Maven and an internet connection for the first run, so Maven can download what it needs. From the project folder, preview the week with:

```bash
mvn -q compile exec:java
```

A preview does not change your data files. To record that you're wearing today's outfit, run this once that day:

```bash
mvn -q compile exec:java -Dexec.args=wear
```

This marks today's top and bottom dirty in `data/wardrobe.json`. Wearing a jacket doesn't mark it dirty. If today is laundry day, `wear` first marks everything clean, assuming the wash is done. If you don't run `wear` on laundry day, the saved wardrobe is not updated for that wash. To undo all uncommitted changes to the wardrobe file, run `git restore data/wardrobe.json`.

To run the tests:

```bash
mvn test
```

### Settings and clothes

Set your laundry day (a full day name, such as `SATURDAY`), latitude and longitude in `data/config.json`. The sample location is Indianapolis. List your clothes in `data/wardrobe.json`, where `category` is `TOP`, `BOTTOM` or `JACKET`, and `warmth` is a number from 1 (light) to 3 (warm).

### How outfits are chosen

Temperatures are in °F. A rounded daily high of 65° or more prefers warmth 1, 45–64° prefers warmth 2, and below 45° prefers warmth 3. If the preferred warmth isn't clean, the closest clean item is used. At a 50% or higher chance of precipitation (shown as "rain"), a clean waterproof jacket is chosen. Below 55°, a jacket is added if one is clean. If no waterproof choice applies or is available, the warmest clean jacket is used.

Lines starting with `!` are warnings: no clean top or bottom, a top or bottom two warmth levels from the preferred one, no waterproof jacket on a rainy day, or no jacket on a cold day.

### Example

Input: the sample files in `data/` (laundry on Wednesday) and the live forecast. Output (forecast values change):

```
Weekly outfit plan (next laundry day: Wed Dec 2)
Sun Nov 29: 49/39°F, 100% rain: Long-sleeve shirt, Jeans, Rain jacket
Mon Nov 30: 44/36°F, 69% rain: T-shirt, Sweatpants, Rain jacket
  ! T-shirt: poor match for this temperature
Tue Dec 1: 43/36°F, 0% rain: Shorts, Winter coat
  ! no clean top
  ! Shorts: poor match for this temperature
Wed Dec 2 [laundry day]: 56/40°F, 0% rain: Long-sleeve shirt, Jeans
Thu Dec 3: 59/48°F, 7% rain: Sweater, Sweatpants
Fri Dec 4: 56/51°F, 89% rain: T-shirt, Shorts, Rain jacket
Sat Dec 5: 56/45°F, 35% rain: no clean clothes
  ! no clean top
  ! no clean bottom
```

### Without a weather connection

If the forecast can't be fetched, you can type up to seven days, starting with today. Enter the high, low and rain chance on one line, and press Enter on an empty line to finish. For example:

```
Could not get the forecast: java.net.ConnectException
Type each day's forecast as: high low rain-chance (for example: 50 40 80)
Temperatures are in °F. Press Enter on an empty line to finish.
2026-11-29: 50 40 80
2026-11-30: 70 55 0
2026-12-01:
```

The program then prints a plan for the days you entered. If you enter no days, it exits without making a plan.