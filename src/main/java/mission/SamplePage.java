package mission;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

import java.util.List;

public class SamplePage extends BasePage {
    public SamplePage() {
        PageFactory.initElements(driver, this);
    }

/**
 * You can use this class to add page objects and methods.
 */

// --- Login Page Locators ---
@FindBy(id = "user-name")
private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    // --- Inventory / Products Page Locators ---
    @FindBy(className = "shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartIcon;

    // --- Cart Page Locators ---
    @FindBy(className = "cart_quantity")
    private List<WebElement> cartItemQuantities;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    // --- Checkout Step One (Information) Locators ---
    @FindBy(id = "first-name")
    private WebElement firstNameInput;

    @FindBy(id = "last-name")
    private WebElement lastNameInput;

    @FindBy(id = "postal-code")
    private WebElement postalCodeInput;

    @FindBy(id = "continue")
    private WebElement continueButton;

    // --- Checkout Step Two (Overview) Locators ---
    @FindBy(className = "inventory_item_price")
    private List<WebElement> overviewItemPrices;

    @FindBy(className = "summary_subtotal_label")
    private WebElement itemTotalLabel;

    @FindBy(className = "summary_tax_label")
    private WebElement taxLabel;

    // --- Page Action Methods ---

    public void login(String username, String password) {
        usernameInput.sendKeys(username);
        passwordInput.sendKeys(password);
        loginButton.click();
    }

    public void addItemToCart(String productName) {
        // SauceDemo uses dynamic IDs like: add-to-cart-sauce-labs-backpack
        String formattedId = "add-to-cart-" + productName.toLowerCase().replace(" ", "-");
        driver.findElement(By.id(formattedId)).click();
    }

    public void removeItemFromCart(String productName) {
        // SauceDemo uses dynamic IDs like: remove-sauce-labs-fleece-jacket
        String formattedId = "remove-" + productName.toLowerCase().replace(" ", "-");
        driver.findElement(By.id(formattedId)).click();
    }

    public int getCartBadgeCount() {
        return Integer.parseInt(cartBadge.getText().trim());
    }

    public void clickShoppingCart() {
        cartIcon.click();
    }

    public void verifyAllCartQuantitiesEqualTo(int expectedQty) {
        Assert.assertFalse(cartItemQuantities.isEmpty(), "Cart is empty!");
        for (WebElement qtyElement : cartItemQuantities) {
            int actualQty = Integer.parseInt(qtyElement.getText().trim());
            Assert.assertEquals(actualQty, expectedQty, "Item quantity mismatch in cart!");
        }
    }

    public void clickCheckout() {
        checkoutButton.click();
    }

    public void enterFirstName(String firstName) {
        firstNameInput.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        lastNameInput.sendKeys(lastName);
    }

    public void enterPostalCode(String zipCode) {
        postalCodeInput.sendKeys(zipCode);
    }

    public void clickContinue() {
        continueButton.click();
    }

    public double calculateSumOfDisplayedItems() {
        double sum = 0.0;
        for (WebElement priceElement : overviewItemPrices) {
            String priceText = priceElement.getText().replace("$", "").trim();
            sum += Double.parseDouble(priceText);
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public double getDisplayedItemTotal() {
        // Text format: "Item total: $53.97"
        String text = itemTotalLabel.getText().replace("Item total: $", "").trim();
        return Double.parseDouble(text);
    }

    public double getDisplayedTax() {
        // Text format: "Tax: $4.32"
        String text = taxLabel.getText().replace("Tax: $", "").trim();
        return Double.parseDouble(text);
    }
}
