# Marvel Hotel: Software Testing Project

DEPI project, Software Testing track. We tested a hotel booking web app (Avengers-themed rooms) with manual test cases in Jira, API tests, and Selenium automation.

Live demo: https://marvelhotel-production.up.railway.app/

## Repository structure

| Folder | Content |
|---|---|
| `system/` | The Marvel Hotel app under test: Java backend with REST API, HTML/CSS/JS front end, SQLite storage (CSV fallback), Dockerfile, Postman collection, test documents in `docs/` |
| `automation/` | Team automation project (Maven): Selenium UI tests, REST Assured API tests, Page Object Model, `testng.xml` |
| `jira/` | Jira export (`Jira.csv`) with epics, stories, test cases and bugs |
| `infographic/` | Project infographic |

## Testing summary

- 105 test cases written in Jira (manual cases plus admin tasks), 9 bugs reported
- Areas: Auth and roles, Rooms and filters, Booking, Admin, API
- 59 automated `@Test` methods in 9 classes
- `automation/.../testng.xml` runs 8 of the 9 classes (48 tests) in one suite; `KnownBugsTest` runs on its own
- Workflow in Jira: To Do, In Progress, Bug Found, Done (Kanban)

## Tools

Java, Maven, Selenium, TestNG, REST Assured, JUnit, Postman, Jira, GitHub, Docker, Railway, SQLite

## Run the app

See `system/README.md`.

## Run the automation

```
cd automation/marvel-hotel-automation
mvn test -DsuiteXmlFile=testng.xml
```

## Team

Seif Mohamed, Yahia Mohamed, Ahmed Mosaad, Filopatir Emeel, Youssef Maged
