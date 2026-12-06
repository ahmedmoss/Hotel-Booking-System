# Marvel Hotel - UI Test Automation (Selenium + TestNG)

Automated UI test suite for the Marvel Hotel Booking System using **Java**, **Selenium WebDriver**, **TestNG**, and the **Page Object Model (POM)** design pattern.

- **Target Application:** https://marvelhotel-production.up.railway.app/

## Project Structure
- `src/main/java/pages/BasePage.java`: Shared WebDriver wrapper methods (`click`, `type`, `waitForVisible`, `getText`, `isDisplayed`).
- `src/test/java/base/BaseTest.java`: Browser setup (`@BeforeMethod` in Firefox Private mode) and teardown (`@AfterMethod`).
- `src/main/java/pages/`: Add your feature's Page Object classes here (`AuthPage`, `RoomsPage`, `BookingPage`, `AdminPage`).
- `src/test/java/tests/`: Add your feature's TestNG test classes here.

## Team Ownership
- **Seif:** Login, Registration & Guest/Admin Permissions
- **Yahia:** Rooms, Details, Search & Filtering
- **Mosaad:** Booking, Cancellation & Double-Booking Prevention
- **Philopater:** Admin Panel, Room & Booking Management
