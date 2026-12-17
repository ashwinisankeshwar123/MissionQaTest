package mission;

import cucumber.api.DataTable;
import cucumber.api.java.en.And;
import cucumber.api.java.en.Given;
import cucumber.api.java.en.Then;
import cucumber.api.java.en.When;
import org.testng.Assert;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.*;


public class StepDefinition extends BasicHttpMethods{

    @Given("^I am on the home page$")
    public void iAmOnTheHomePage() {
        HomePage.homePage();
    }

    @And("I login in with username and password")
    public void iLoginInWithUsernameAndPassword() {
        String username = LoadProp.getProperty("username");
        String password = LoadProp.getProperty("password");
        iniClass.samplePage.login(username, password);
    }

    @And("I add the following items to the basket")
    public void iAddTheFollowingItemsToTheBasket(DataTable dataTable) {
        List<String> items = dataTable.asList(String.class);
        for (String item : items) {
            iniClass.samplePage.addItemToCart(item.trim());
        }
    }

    @And("^I  should see (\\d+) items added to the shopping cart$")
    public void iShouldSeeItemsAddedToTheShoppingCart(int expectedCount) {
        int actualCount = iniClass.samplePage.getCartBadgeCount();
        Assert.assertEquals(actualCount, expectedCount, "Cart badge item count mismatch!");
    }

    @And("I click on the shopping cart")
    public void iClickOnTheShoppingCart() {
        iniClass.samplePage.clickShoppingCart();
    }

    @And("^I verify that the QTY count for each item should be (\\d+)$")
    public void iVerifyThatTheQTYCountForEachItemShouldBe(int expectedQty) {
        iniClass.samplePage.verifyAllCartQuantitiesEqualTo(expectedQty);
    }

    @And("I remove the following item:")
    public void iRemoveTheFollowingItem(DataTable dataTable) {
        List<String> itemsToRemove = dataTable.asList(String.class);
        for (String item : itemsToRemove) {
            iniClass.samplePage.removeItemFromCart(item.trim());
        }
    }

    @And("I click on the CHECKOUT button")
    public void iClickOnTheCHECKOUTButton() {
        iniClass.samplePage.clickCheckout();
    }

    @And("I type First Name")
    public void iTypeFirstName() {
        iniClass.samplePage.enterFirstName(LoadProp.getProperty("FirstName"));
    }

    @And("I type Last Name")
    public void iTypeLastName() {
        iniClass.samplePage.enterLastName(LoadProp.getProperty("LastName"));
    }

    @And("^I type ZIP\\/Postal Code$")
    public void iTypeZIPPostalCode() {
        iniClass.samplePage.enterPostalCode(LoadProp.getProperty("ZIPCode"));
    }

    @When("I click on the CONTINUE button")
    public void iClickOnTheCONTINUEButton() {
        iniClass.samplePage.clickContinue();
    }

    @Then("Item total will be equal to the total of items on the list")
    public void itemTotalWillBeEqualToTheTotalOfItemsOnTheList() {
        double expectedSum = iniClass.samplePage.calculateSumOfDisplayedItems();
        double actualItemTotal = iniClass.samplePage.getDisplayedItemTotal();
        Assert.assertEquals(actualItemTotal, expectedSum, 0.01, "Item total does not match sum of items!");
    }

    @And("^a Tax rate of (\\d+) % is applied to the total$")
    public void aTaxRateOfIsAppliedToTheTotal(int taxRatePercent) {
        double itemTotal = iniClass.samplePage.getDisplayedItemTotal();
        double expectedTax = Math.round((itemTotal * (taxRatePercent / 100.0)) * 100.0) / 100.0;
        double actualTax = iniClass.samplePage.getDisplayedTax();
        Assert.assertEquals(actualTax, expectedTax, 0.01, "Applied tax does not match " + taxRatePercent + "%!");
    }


    // API Scripts

    private Response response;
    private int totalUsersFromApi;
    private int totalPages;
    private int pageNumber;
    private final List<Integer> allUserIds = new ArrayList<>();


    // --- Existing API Stub Steps ---

    // ==================== SCENARIO 1: LIST USERS ====================

    @Given("I get the default list of users for on 1st page")
    public void iGetTheDefaultListOfUsersForOn1stPage() {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("page", 1);

        response = sendGetRequest("/users");

        Assert.assertEquals(response.getStatusCode(), 200, "Failed to fetch page 1 users!");

        Assert.assertEquals(response.jsonPath().getInt("page"), 1, "Failed to fetch page 1 users!");

    }

    @When("I get the list of all users within every page")
    public void iGetTheListOfAllUsersWithinEveryPage() {

        totalUsersFromApi = response.jsonPath().getInt("total");
        totalPages = response.jsonPath().getInt("total_pages");

        allUserIds.clear();
        for (int page = 1; page <= totalPages; page++) {
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("page", page);

            Response pageResponse = sendGetRequestWithQueryParams("/users", queryParams);

            Assert.assertEquals(pageResponse.getStatusCode(), 200, "Failed to fetch page " + page);

            List<Integer> idsOnPage = pageResponse.jsonPath().getList("data.id");
            allUserIds.addAll(idsOnPage);
        }
    }

    @Then("I should see total users count equals the number of user ids")
    public void iShouldSeeTotalUsersCountEqualsTheNumberOfUserIds() {

        Assert.assertEquals(allUserIds.size(), totalUsersFromApi,
                "Total user IDs collected across pages does not match 'total' count!");
    }

    // ==================== SCENARIO 2 & 3: SINGLE USER ====================

    @Given("^I make a search for an existing user (\\d+)$")
    public void iMakeASearchForAnExistingUser(int userId) {
        Map<String, Object> pathParams = new HashMap<>();

        System.out.println(userId);
        pathParams.put("id", userId);

        response = sendGetRequestWithPathParams("/users/{id}", pathParams);

        Assert.assertEquals(response.getStatusCode(), 200, "Failed to fetch user data!");

    }

    @Then("I should see the following user data")
    public void iShouldSeeTheFollowingUserData(DataTable dataTable) {
        Assert.assertEquals(response.getStatusCode(), 200, "Expected 200 OK for single user!");
        List<Map<String, String>> expectedData = dataTable.asMaps(String.class, String.class);

        String expectedFirstName = expectedData.get(0).get("first_name");
        String expectedEmail = expectedData.get(0).get("email");

        String actualFirstName = response.jsonPath().getString("data.first_name");
        String actualEmail = response.jsonPath().getString("data.email");

        Assert.assertEquals(actualFirstName, expectedFirstName, "First name mismatch!");
        Assert.assertEquals(actualEmail, expectedEmail, "Email mismatch!");
    }


    @Given("^I make a search for a non existing user (\\d+)$")
    public void iMakeASearchForANonExisting(int userId) {
        Map<String, Object> pathParams = new HashMap<>();

        System.out.println(userId);
        pathParams.put("id", userId);

        response = sendGetRequestWithPathParams("/users/{id}", pathParams);

        Assert.assertEquals(response.getStatusCode(), 404, "User data exists!");

    }

    // ==================== SCENARIO 4: CREATE A USER ====================

    @Given("^I create a user with following (\\S+) (\\S+)$")
    public void iCreateAUserWithFollowing(String name, String job) {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", name);
        requestBody.put("job", job);

        response = sendPostRequest("/users", requestBody);

        Assert.assertEquals(response.getStatusCode(), 201, "Expected 201 Created!");

    }

    @Then("response should contain the following data")
    public void responseShouldContainTheFollowingData(DataTable dataTable) {
        Assert.assertEquals(response.getStatusCode(), 201, "Expected 201 Created!");
        List<String> expectedKeys = dataTable.asLists(String.class).get(0);


        for (String key : expectedKeys) {
            Assert.assertNotNull(response.jsonPath().get(key),
                    "Expected field '" + key + "' is missing or null in response!");
        }
    }


    // ==================== SCENARIO 5 & 6: LOGIN ====================

    @Given("I login successfully with the following data")
    public void iLoginWithTheFollowingData(DataTable dataTable) {
        List<Map<String, String>> credentials = dataTable.asMaps(String.class, String.class);
        Map<String, String> loginPayload = new HashMap<>();

        String email = credentials.get(0).get("Email");
        String password = credentials.get(0).get("Password");

        if (email != null && !email.trim().isEmpty()) {
            loginPayload.put("email", email.trim());
        }
        if (password != null && !password.trim().isEmpty()) {
            loginPayload.put("password", password.trim());
        }

        response = sendPostRequest("/login", loginPayload);

        Assert.assertEquals(response.getStatusCode(), 200, "Login status code mismatch!");

    }

    @Then("^I should get a response code of (\\d+)$")
    public void iShouldGetAResponseCodeOf(int expectedStatusCode) {

        Assert.assertEquals(response.getStatusCode(), expectedStatusCode, "Login status code mismatch!");
    }

    @Given("I login unsuccessfully with the following data")
    public void iLoginUnsuccessfullyWithTheFollowingData(DataTable dataTable) {
        List<Map<String, String>> credentials = dataTable.asMaps(String.class, String.class);
        Map<String, String> loginPayload = new HashMap<>();

        String email = credentials.get(0).get("Email");
        String password = credentials.get(0).get("Password");

        if (email != null && !email.trim().isEmpty()) {
            loginPayload.put("email", email.trim());
        }
        if (password != null && !password.trim().isEmpty()) {
            loginPayload.put("password", password.trim());
        }

        response = sendPostRequest("/login", loginPayload);

        Assert.assertEquals(response.getStatusCode(), 400, "Login status code mismatch!");
    }

    @And("I should see the following response message:")
    public void iShouldSeeTheFollowingResponseMessage(DataTable dataTable) {
        String expectedRaw = dataTable.asLists(String.class).get(0).get(0);
        String expectedError = expectedRaw.split(":")[1].replace("\"", "").trim();

        String actualError = response.jsonPath().getString("error");

        Assert.assertEquals(actualError, expectedError, "Error message mismatch!");
    }

    // ==================== SCENARIO 7: DELAYED RESPONSE ====================

    @Given("I wait for the user list to load")
    public void iWaitForTheUserListToLoad() {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("delay", 3);

        response = sendGetRequestWithQueryParams("/users", queryParams);

        Assert.assertEquals(response.getStatusCode(), 200, "Delayed response failed!");
    }

    @Then("I should see that every user has a unique id")
    public void iShouldSeeThatEveryUserHasAUniqueId() {
        List<Integer> ids = response.jsonPath().getList("data.id");
        Set<Integer> uniqueIds = new HashSet<>(ids);

        Assert.assertEquals(uniqueIds.size(), ids.size(),
                "Duplicate user IDs found in the delayed response!");
    }

}
