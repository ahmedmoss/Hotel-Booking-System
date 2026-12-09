# Marvel Hotel

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-43B02A?logo=selenium&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-FF6C37)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)

A hotel booking web app with Avengers-themed rooms, built as a DEPI Software Testing graduation project: the app itself, 105 manual test cases tracked in Jira, and an automated Selenium and REST Assured suite.

**Live demo:** https://marvelhotel-production.up.railway.app/

## What it does

- **Guest** — registers, signs in, browses rooms, filters by room type, books a room, cancels a booking.
- **Admin** — adds rooms, edits price and capacity, takes a room off the market, and manages every booking.
- A booking is rejected when the room is already taken for those dates. Back-to-back stays are allowed.
- Java REST API, SQLite storage with a CSV fallback, and a single-page HTML/CSS/JS front end served by the same process.

## Tech stack

Java and a REST API on the JDK HTTP server, SQLite, plain HTML/CSS/JS, Maven, Docker, Railway for hosting. Testing with Jira, Postman, Selenium WebDriver, TestNG and REST Assured.

## Repository layout

```
system/         the application (Java API, front end, SQLite, Postman collection, docs)
automation/     Selenium + TestNG + REST Assured suite
jira/           Jira board export
infographic/    project infographic
Presentation/   final presentation
```

## Testing

**Manual.** 105 test cases on a Jira Kanban board, written as epics, user stories and test cases with steps, expected result and priority. Black box, white box and experience-based techniques, plus static testing through code review.

**Automation.** 81 tests in 11 classes, one class per team member's area. Page Object Model with a shared `BasePage` and `BaseTest`, Selenium for the UI, REST Assured for the API. `testng.xml` runs 70 of them as one suite; `KnownBugsTest` is kept separate because it is written against behaviour that is still missing. The suite runs against the live site, so no local server is needed.

## Run it

Requires Java 11 or newer.

```bash
cd system
./build.sh
./run-api.sh 8080
```

Then open http://localhost:8080.

With Docker:

```bash
docker build -t marvel-hotel system
docker run -p 8080:8080 marvel-hotel
```

## Run the tests

```bash
cd automation/marvel-hotel-automation
mvn test -DsuiteXmlFile=testng.xml
```

Firefox is needed for the page-object tests and Chrome for the admin suite.

## Team

| Member | Area |
| --- | --- |
| Seif Mohamed | Authentication, registration, roles and permissions |
| Yahia Mohamed | Rooms, search and filters |
| Ahmed Mosaad | Booking and cancellation |
| Filopatir Emeel | Admin panel |
| Youssef Maged | API, Postman and storage |

DEPI — Software Testing, 2026.
