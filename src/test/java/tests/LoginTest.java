package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;

public class LoginTest {
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod
    public void configurarNavegador() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://saucedemo.com");
        loginPage = new LoginPage(driver);
    }

    @Test
    public void validarLoginExitoso() {
        // Ejecutamos la acción usando el Page Object
        loginPage.iniciarSesion("standard_user", "secret_sauce");

        // Validamos con TestNG que la URL cambió a la página de inventario
        String urlActual = driver.getCurrentUrl();
        Assert.assertTrue(urlActual.contains("inventory.html"), "El inicio de sesión falló");
    }

    @AfterMethod
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }
}
