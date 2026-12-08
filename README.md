# Marvel Hotel: Software Testing Project

A hotel booking web app built around seven Avengers-themed rooms, tested end to end: manual test cases in Jira, the REST API checked with Postman and REST Assured, and Selenium UI tests on top.

DEPI (Digital Egypt Pioneers Initiative) graduation project, Software Testing track. Team of five.

Live demo: <https://marvelhotel-production.up.railway.app/>

Demo accounts:

| Role | Email | Password |
|---|---|---|
| Guest | `guest@marvel.test` | `Hero123!` |
| Admin | `admin@marvel.test` | `Assemble123!` |

## Repository layout

| Path | Contents |
|---|---|
| `system/` | The application under test. Java REST API, the HTML/CSS/JS site it serves, SQLite storage with a CSV fallback, Dockerfile, Postman collection, manual test documents |
| `automation/marvel-hotel-automation/` | Maven project with Selenium UI tests and REST Assured API tests, Page Object Model, `testng.xml` |
| `system/selenium/` | An earlier standalone JUnit 5 suite, kept for reference |
| `jira/Jira.csv` | Jira export of the whole board: epics, user stories, test cases, admin cases, bugs |
| `infographic/InfoGraphic.jpeg` | One-page project roadmap |
| `Presentation/Marvel-Hotel-Presentation.pptx` | 15 slides used for the project defense |

## The system under test (`system/`)

### What it does

One page, three views: Explore rooms, My bookings, Room control. Every screen talks to the REST API over `fetch`; the API and the console app share one database.

| Role | Can do |
|---|---|
| Visitor | Browse the seven rooms, filter by type, check availability for dates and party size |
| Guest | Register, sign in, book an available room, see own reservations, cancel own reservations |
| Admin | Everything a guest can do, plus add rooms, change rate and capacity, take a room off the market, list every reservation, cancel any booking, export reservations |

### Room catalog

The catalog `HotelService.seedIfEmpty()` writes into an empty database. Prices are EGP per night.

| ID | Room | Type | Rate | Sleeps | Hero |
|---|---|---|---|---|---|
| R101 | Stark Tower Suite | Suite | 3,200 | 2 | Iron Man |
| R102 | Captain's Quarters | Deluxe | 2,400 | 2 | Captain America |
| R103 | Asgard Sky Suite | Suite | 3,800 | 4 | Thor |
| R104 | Gamma Garden Room | Standard | 1,600 | 2 | Hulk |
| R105 | Widow's Hideout | Deluxe | 2,200 | 2 | Black Widow |
| R106 | Wakanda Royal Room | Suite | 3,500 | 3 | Black Panther |
| R107 | Friendly Neighborhood Suite | Suite | 2,900 | 2 | Spider-Man |

### Rules the tests are built around

These live in `service/BookingService.createBooking()` and each one has a matching test case:

- Check-out must be after check-in, and check-in cannot be in the past.
- Guests must be at least 1 and at most the room capacity.
- A room the admin marked unavailable cannot be booked.
- A CONFIRMED booking blocks the same room for overlapping dates. Back-to-back stays are allowed: one guest checking out on the day the next checks in does not overlap.
- The total (`nights x nightly rate`) is stored on the booking, so changing a room price later leaves existing bookings alone.
- A guest can cancel only their own booking. An admin can cancel any booking.

### Layers

```
web/            index.html, app.js, styles.css, assets/*.jpg   (served by the Java process)
api/            ApiServer.java        routes on the JDK HttpServer, no framework
service/        HotelService, BookingService, AuthService
storage/        Storage interface -> SQLiteStorage (default), CsvStorage
model/          Room, Booking, User (Guest, Admin), RoomType, BookingStatus, Role, Hero
exceptions/     seven checked exceptions, mapped to HTTP status codes
Main.java       --api [port], --storage csv, --data DIR
ConsoleApp      the same services behind a menu
```

- `web/` is served by the same process on the same port, so the UI and the API share one origin and one database.
- `AuthService` hashes passwords with PBKDF2-HMAC-SHA256, 65,536 iterations, one random salt per user. Plain passwords are never stored.
- `SQLiteStorage` wraps every save in a transaction and uses `PreparedStatement` throughout.
- `CsvStorage` keeps the same data in `rooms.csv`, `users.csv` and `bookings.csv` under the data directory.
- Session tokens are `UUID`s held in a `ConcurrentHashMap` inside `ApiServer`, cleared on restart.

### Data model

SQLite file `data/marvelhotel.db`, created on first start:

| Table | Columns |
|---|---|
| `rooms` | `id` (PK), `name`, `type`, `price`, `capacity`, `available`, `hero` |
| `users` | `id` (PK), `name`, `email` (unique), `password_hash`, `role` |
| `bookings` | `id` (PK), `guest_email`, `room_id`, `room_name`, `check_in`, `check_out`, `guests`, `total`, `status`, `created_at` |

`room_name` and `total` are copied onto the booking on purpose. A rename or a price change must not rewrite history.

The committed `system/data/marvelhotel.db` is not a clean seed. It holds the state the tests left behind: eight rooms, including an extra `R108` added through the admin panel, R101 edited to 5,200 EGP for 1 guest, R102 taken off the market, five accounts and seven bookings. Delete the file before a demo to get the catalog above back.

### REST API

`api/ApiServer.java`, listening on port 8080.

| Method | Path | Auth | Notes |
|---|---|---|---|
| `GET` | `/api/health` | none | `{"hotel":"Marvel Hotel","status":"ok"}` |
| `GET` | `/api/rooms` | none | Optional `type`, `guests`, `checkIn`, `checkOut`. With dates it returns only rooms free for the whole stay |
| `GET` | `/api/rooms/{id}` | none | 404 for an unknown id |
| `POST` | `/api/auth/register` | none | `{name, email, password}`, 201 |
| `POST` | `/api/auth/login` | none | `{email, password}`, returns `token` and `user` |
| `GET` | `/api/bookings` | `X-Auth-Token` | Guests see their own, admins see every booking |
| `POST` | `/api/bookings` | `X-Auth-Token` | `{roomId, checkIn, checkOut, guests}`, 201 |
| `DELETE` | `/api/bookings/{id}` | `X-Auth-Token` | Guest: own booking. Admin: any booking |
| `POST` | `/api/rooms` | admin token | `{name, type, price, capacity, hero}` |
| `PATCH` | `/api/rooms/{id}` | admin token | `{price?, capacity?, available?}` |

Error codes: 400 for a validation failure or unreadable JSON, 401 for a missing or unknown token, 403 for a forbidden action, 404 for an unknown room or route, 409 for an unavailable room or an overlapping booking.

The Postman collection is `system/postman/Marvel-Hotel-API.postman_collection.json`: four folders and 18 requests, each one carrying its own `pm.test` assertions. It runs against `{{baseUrl}}` = `http://localhost:8080/api`, and the two login requests store their tokens in the collection variables the later requests use.

### Run it

```bash
cd system
./build.sh              # javac if a JDK is present, otherwise the bundled ECJ compiler
./run-api.sh 8080       # REST API and the site on http://localhost:8080/
./run.sh                # console app
./run.sh --storage csv  # console app on CSV files instead of SQLite
```

Windows scripts mirror the same four commands (`build.bat`, `run-api.bat`, `run.bat`).

Docker:

```bash
docker build -t marvel-hotel system
docker run -p 8080:8080 marvel-hotel
```

The image is `eclipse-temurin:17-jdk`, runs `build.sh` during the build, then `run-api.sh ${PORT:-8080}`. Railway deploys that image.

## Manual testing

The Jira project is team-managed, key `KAN`, named "Testing Marvel Hotel". The board is Kanban: To Do, In Progress, Bug Found, Done. No sprints.

### What is on the board

Counted from `jira/Jira.csv`, exported on 6 Dec 2026:

| Issue type | Count | Status |
|---|---|---|
| Epic | 4 | all Done |
| User story | 23 | 20 Done, 2 In Progress, 1 To Do |
| Test case | 89 | 87 Done, 2 Bug Found |
| Task (admin test cases) | 16 | all Done |
| Bug | 14 | 12 Done, 2 Bug Found |
| **Total** | **147** | |

105 manual test cases were written and executed: the 89 `Test Case` issues plus the 16 admin cases, which were logged as `Task` issues `KAN-222` to `KAN-237`.

### Coverage per area

| Area | Owner | Cases | Defects found |
|---|---|---|---|
| Authentication and roles | Seif | 14 | 2 |
| Rooms, search and filters | Yahia | 38 | 7 |
| Booking and cancellation | Ahmed | 21 | 0 |
| API, Postman and storage | Youssef | 16 | 0 |
| Admin panel | Filopatir | 16 | 5 |
| **Total** | | **105** | **14** |

### Design techniques

- Equivalence partitioning on booking inputs and on authentication (valid, invalid, duplicate, malformed).
- Boundary value analysis on the edges the code actually checks: capacity 0/1/4/5, price 0/1, guests 1 and capacity+1, check-in today and yesterday, and the password minimum, which is 6 characters in `AuthService` but was specified as 8 (KAN-131).
- White-box coverage of the validation chain in `BookingService.createBooking` (every `throw` is a branch) and a decision table for `Booking.blocksRange`, which is where the overlap rule lives.
- Error guessing for the things that break in practice: email typed in different case, app restart after a booking, a room name containing a comma in the CSV export, a request with no token, garbage typed into the console.

Case IDs follow the area: `TC-01` to `TC-25` for the rooms and admin work, `TC-Y-01` to `TC-Y-16` for the API, `MH-AUTH-*` and `MH-PERM-*` for authentication and permissions, `ADM-TC-01` to `ADM-TC-16` for the admin panel. The case text, steps, expected result and test data are in the Jira issues; `system/docs/Manual-Test-Cases.md` holds the black-box and white-box tables behind them.

### Defects

| Key | Area | Priority | Status | Summary |
|---|---|---|---|---|
| KAN-132 | Admin UI | Highest | Bug Found | Missing "Cancel booking" button on booking cards |
| KAN-131 | Auth | Medium | Bug Found | Registration accepts a 7-character password |
| KAN-166 | Rooms | High | Done | Price filter does nothing (API and UI) |
| KAN-213 | Rooms | High | Done | Availability filter ignored by the API, no filter in the UI |
| KAN-241 | Admin, security | High | Done | Admin DOM sections shipped to guest accounts |
| KAN-238 | Admin | High | Done | Export reservations downloads nothing and shows no feedback |
| KAN-214 | Rooms | Medium | Done | Search by room name or number does not work |
| KAN-215 | API | Medium | Done | Adding a room without a price returns 500 |
| KAN-217 | Rooms | Medium | Done | Room number is not shown on the rooms page |
| KAN-239 | Admin | Medium | Done | Two rooms can share the same name |
| KAN-240 | Admin | Medium | Done | Price field accepts decimals such as 100.5 |
| KAN-216 | API | Low | Done | Decimal price silently saved as a whole number |
| KAN-218 | Admin | Low | Done | Every room added from the UI gets the Captain America image |
| KAN-242 | Admin | Low | Done | "Mark unavailable" disables a room with no confirmation |

The nine bugs from the manual pass are KAN-131, KAN-132, KAN-166 and KAN-213 to KAN-218. The five KAN-238 to KAN-242 came out of the admin panel work on 5 Dec and were fixed the same day.

### Static testing

`system/docs/Static-Testing-Report.md` is a checklist-based code review of `src/com/marvelhotel`, about 26 classes, no code executed. Ten findings, `MH-CR-001` to `MH-CR-010`. Four are fixed: PBKDF2 password storage, `PreparedStatement` everywhere, transactional saves, and role checks moved into the `User` hierarchy. Six stay open as documented limitations, all Low or Info, for example tokens that never expire and a JSON parser that only handles flat objects.

## Test automation (`automation/marvel-hotel-automation/`)

Maven project. Java source and target 26, Selenium 4.51.0, TestNG 7.11.0, REST Assured 5.5.0.

### Structure

| Package | Classes | What they hold |
|---|---|---|
| `src/main/java/pages` | `BasePage`, `Locators`, `AuthPage`, `RoomsPage`, `RoomFormPage`, `SignInPage`, `RoomBasePage` | Page objects. `BasePage` wraps `click`, `type`, `getText`, `isDisplayed`, `waitForVisible` around a 10-second `WebDriverWait`. `Locators` keeps the `By.id` and CSS selectors plus `TestData` (site URL, demo accounts, second guest account). `RoomBasePage` adds the helpers the room tests share: `numberIn`, `browserValidationMessage`, `selectByText` |
| `src/test/java/base` | `BaseTest`, `BaseTestPOM`, `RoomBaseTest` | Browser lifecycle. `BaseTest` and `BaseTestPOM` open Firefox in private mode with a 5-second implicit wait in `@BeforeMethod` and quit in `@AfterMethod`. `RoomBaseTest` adds the admin credentials |
| `src/test/java/TESTS` | 11 test classes | The tests themselves |

### Test classes

| Class | Kind | `@Test` | Covers |
|---|---|---|---|
| `AuthAndPermTest` | UI | 11 | Guest and admin login, registration, duplicate email, short password, empty fields, bad email format, logout, admin tab hidden from guests and visitors |
| `RoomsCatalogueTest` | UI | 3 | R101 and R107 details, all seven rooms with no type filter |
| `RoomTypeFilterTest` | UI | 3 | Suite returns 4 rooms, Deluxe 2, Standard 1 |
| `AddRoomTest` | UI | 6 | Admin adds a room with capacity 1, 2, 3, 4 and with price 1 and 1,500 |
| `RoomFormTest` | UI | 8 | Rejected capacity 0 and 5, rejected price 0 and 1, edits on R102 and R104, old value kept after a rejected change |
| `DisabledRoomTest` | UI | 2 | A disabled room cannot be booked and drops out of the available list |
| `BookingTestClean` | UI | 6 | Booking with valid data, total for one and three nights, price snapshot after an admin edit, two guests on different dates, cancellation |
| `MarvelHotelUiTest` | UI | 16 | The admin suite, `ADM-TC-01` to `ADM-TC-16`: add, update, disable and reopen rooms, all reservations, cancel any booking, export reservations, guest blocked from the admin panel. Runs in Chrome |
| `ApiTest` | API | 13 | REST Assured: register, login, wrong password, list rooms, 404, book, double booking returns 409, back-to-back stay, cancel, admin price change, disabled room, missing token, invalid JSON |
| `RoomApiTest` | API | 2 | Plain `java.net.http`: R999 and a room number outside R101 to R107 return 404 with the `RoomNotFoundException` message |
| `KnownBugsTest` | UI | 11 | Price range, availability and name search filters. Written against the open defects, so it fails until those features exist |

That is 81 `@Test` methods across 11 classes.

### The suite file

`testng.xml` declares one suite, "Marvel Hotel Full Automation Suite", with one `<test>` block listing ten classes in this order: `AuthAndPermTest`, `ApiTest`, `RoomsCatalogueTest`, `RoomTypeFilterTest`, `AddRoomTest`, `RoomFormTest`, `DisabledRoomTest`, `RoomApiTest`, `BookingTestClean`, `MarvelHotelUiTest`. 70 tests.

`KnownBugsTest` is left out on purpose. It documents behaviour that is still missing, and a suite that always fails stops being useful as a regression signal. Run it on its own when you want to see the current state of those defects.

### Run it

```bash
cd automation/marvel-hotel-automation
mvn test -DsuiteXmlFile=testng.xml     # 10 classes, 70 tests
mvn test -Dtest=KnownBugsTest          # 11 tests, expected to fail
```

The tests run against the live site, not a local server. The URL is set in `base/BaseTest.java` (`BASE_URL`) and `pages/Locators.java` (`TestData.ROOMS_URL`), both pointing at `https://marvelhotel-production.up.railway.app/`. To test a local build, change those two constants.

Firefox is needed for the page-object tests, Chrome for `MarvelHotelUiTest`. Selenium 4 fetches the matching drivers itself, so only the browsers have to be installed.

`BookingTestClean` and `ApiTest` use fixed dates (`2026-12-10` to `2026-12-11` and `2027-03-01` to `2027-03-04`). Change them before a second run, otherwise the overlap rule rejects the booking and the test fails for the wrong reason.

### `system/selenium/`

An earlier standalone suite: JUnit 5, one page object (`MarvelHotelPage`) and eight `@Test` methods covering the seven hero rooms, the Suite filter, a 4-guest search, guest sign-in, a wrong password, the full booking flow and the admin section. It defaults to `marvelhotel.seifmohame185.workers.dev`, which returns 404 now. Point it elsewhere with `-Dbase.url=https://marvelhotel-production.up.railway.app/`. `automation/` replaced it.

## The rest of the repository

- `jira/Jira.csv` is a full export of the board: summary, issue type, status, priority, reporter, parent epic, and the custom fields used for test cases (steps, expected result, actual result, precondition, test data). Open it in Jira's CSV importer or any spreadsheet.
- `infographic/InfoGraphic.jpeg` is the one-page roadmap: project overview, test scope, approach, architecture, stack, test lifecycle, deployment, and the outcome numbers from the 4 Dec review.
- `Presentation/Marvel-Hotel-Presentation.pptx` is the deck: the team and their areas, the system under test, the numbers, manual statistics per area, the bug reports, how everything is documented in Jira, the Kanban workflow, the automation framework, the STLC, the bug life cycle, a demo of the site and the tech stack.

## Numbers, and where they come from

| Number | Value | Source |
|---|---|---|
| Manual test cases | 105 (89 test cases + 16 admin cases) | `jira/Jira.csv` |
| Defects logged | 14 (12 resolved, 2 open) | `jira/Jira.csv` |
| Jira issues | 147 | `jira/Jira.csv` |
| Automated tests | 81 in 11 classes | `automation/marvel-hotel-automation/src/test/java/TESTS` |
| Tests in the main suite | 70 in 10 classes | `testng.xml` |

The deck and the infographic were made on 4 Dec, when the numbers were 105 test cases, 9 bugs and 59 automated tests in 9 classes (48 in the suite). The admin panel work on 5 Dec added five defects and 22 more tests, most of them in `MarvelHotelUiTest`. The tables above describe the repository as it stands.

## Known gaps

- No payment step and no email. A booking is a database row, and the site says so in the footer.
- The committed SQLite file and the live Railway database both contain edits made during testing, so neither matches the seed catalog exactly. Delete `system/data/marvelhotel.db` for a clean start.
- `system/README.md` and `system/docs/Manual-Test-Cases.md` still refer to a `test/` folder, `./run-tests.sh` and 43 JUnit tests. Those files are not part of this repository. The executable proof is the automation project.
- `KnownBugsTest` fails by design, and `testng.xml` excludes it.
- API tokens live in memory only, so restarting the server signs everyone out (`MH-CR-005`).

## Team

| Member | Area |
|---|---|
| Seif Mohamed | Authentication, registration, roles and permissions |
| Yahia Mohamed | Rooms, search and filters |
| Ahmed Mosaad | Booking and cancellation |
| Filopatir Emeel | Admin panel |
| Youssef Maged | API, Postman and storage |

The Jira export spells three of them differently: Yahya Mohameed, Ahmed Mossad, youssef maged. Same five people.
