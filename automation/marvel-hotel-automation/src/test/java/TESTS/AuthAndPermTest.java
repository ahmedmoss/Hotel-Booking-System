package TESTS;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AuthPage;

public class AuthAndPermTest extends BaseTest {

    @Test(priority = 1, description = "Verify valid login with Demo Guest account")
    public void testValidGuestLogin() {
        AuthPage auth = new AuthPage(driver);
        auth.loginAsDemoGuest();

        Assert.assertTrue(auth.isLoggedIn(), "Sign out button should be visible after Guest login");
        Assert.assertFalse(auth.isAdminTabVisible(), "Room control (Admin) tab MUST be hidden for Guest");
    }

    @Test(priority = 2, description = "Verify valid login with Demo Admin account and Admin tab visibility")
    public void testValidAdminLogin() {
        AuthPage auth = new AuthPage(driver);
        auth.loginAsDemoAdmin();

        Assert.assertTrue(auth.isLoggedIn(), "Sign out button should be visible after Admin login");
        Assert.assertTrue(auth.isAdminTabVisible(), "Room control (Admin) tab MUST be visible for Admin");
    }

    @Test(priority = 3, description = "Verify new user registration with unique email")
    public void testValidNewUserRegistration() {
        AuthPage auth = new AuthPage(driver);
        String uniqueEmail = "seif_" + System.currentTimeMillis() + "@marvel.test";

        auth.register("Seif Mohamed", uniqueEmail, "Hero1234!");

        Assert.assertTrue(auth.isLoggedIn(), "User should be automatically logged in after registration");
        Assert.assertTrue(auth.getWelcomeMessage().contains("Seif"), "Welcome message should display registered user name");
        Assert.assertFalse(auth.isAdminTabVisible(), "Newly registered user should have Guest role, not Admin");
    }

    @Test(priority = 4, description = "Verify login fails with wrong password")
    public void testInvalidPasswordLogin() {
        AuthPage auth = new AuthPage(driver);
        auth.login("guest@marvel.test", "WrongPass999!");

        Assert.assertFalse(auth.isLoggedIn(), "User should NOT be logged in with invalid password");
        Assert.assertFalse(auth.getErrorMessage().isEmpty(), "Error message should appear on failed login");
    }

    @Test(priority = 5, description = "Verify visitor (unauthenticated) cannot see Admin tab and can view empty My Bookings")
    public void testVisitorPermissions() {
        AuthPage auth = new AuthPage(driver);

        Assert.assertFalse(auth.isAdminTabVisible(), "Admin tab must be hidden for unauthenticated visitor");
        auth.click(auth.myBookingsTab);
        Assert.assertTrue(auth.isDisplayed(auth.bookingsViewSection), "My bookings section should be displayed for visitor");
        Assert.assertFalse(auth.isLoggedIn(), "Visitor should remain unauthenticated");
    }

    @Test(priority = 6, description = "Verify logout clears session and hides Sign out button")
    public void testLogout() {
        AuthPage auth = new AuthPage(driver);
        auth.loginAsDemoGuest();
        Assert.assertTrue(auth.isLoggedIn());

        auth.logout();

        Assert.assertTrue(auth.isDisplayed(auth.signInBtn), "Sign in button should reappear after logout");
        Assert.assertFalse(auth.isAdminTabVisible(), "Admin tab should remain hidden after logout");
    }

    @Test(priority = 7, description = "Verify registration fails when using an already registered email")
    public void testDuplicateEmailRegistration() {
        AuthPage auth = new AuthPage(driver);
        auth.register("Duplicate User", "guest@marvel.test", "Hero1234!");

        Assert.assertFalse(auth.isLoggedIn(), "Registration should fail for duplicate email");
        Assert.assertFalse(auth.getErrorMessage().isEmpty(), "Error message should be shown for duplicate email");
    }

    @Test(priority = 8, description = "BVA: Verify registration is blocked when password is less than 6 characters")
    public void testShortPasswordBoundary() {
        AuthPage auth = new AuthPage(driver);
        String uniqueEmail = "bva_" + System.currentTimeMillis() + "@marvel.test";

        auth.register("BVA User", uniqueEmail, "12345"); // 5 chars (minlength is 6)

        Assert.assertFalse(auth.isLoggedIn(), "User should NOT be registered with a 5-character password");
        Assert.assertTrue(auth.isDisplayed(auth.authDialog), "Auth modal should stay open due to validation failure");
    }

    @Test(priority = 9, description = "Verify login is blocked when email and password fields are empty")
    public void testEmptyLoginFields() {
        AuthPage auth = new AuthPage(driver);
        auth.openAuthModal();
        auth.click(auth.submitBtn);

        Assert.assertFalse(auth.isLoggedIn(), "User should NOT be logged in with empty credentials");
        Assert.assertTrue(auth.isDisplayed(auth.authDialog), "Auth modal should remain open");
    }

    @Test(priority = 10, description = "Verify login is blocked when email format is invalid")
    public void testInvalidEmailFormat() {
        AuthPage auth = new AuthPage(driver);
        auth.login("invalid-email-format", "Hero123!");

        Assert.assertFalse(auth.isLoggedIn(), "User should NOT be logged in with invalid email format");
        Assert.assertTrue(auth.isDisplayed(auth.authDialog), "Auth modal should remain open due to HTML5 email validation");
    }

    @Test(priority = 11, description = "Verify Guest user cannot see or access the Admin view section")
    public void testGuestCannotAccessAdminSection() {
        AuthPage auth = new AuthPage(driver);
        auth.loginAsDemoGuest();

        Assert.assertFalse(auth.isAdminTabVisible(), "Admin navigation button must be hidden");
        Assert.assertFalse(auth.isDisplayed(auth.adminViewSection), "Admin view container must remain hidden for Guest");
    }
}