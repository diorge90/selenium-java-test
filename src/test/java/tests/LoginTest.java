package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;

public class LoginTest {
    private WebDriver driver;
    private LoginPage loginPage;

//    @BeforeMethod
//    public void configurarNavegador() {
//        driver = new ChromeDriver();
//        driver.manage().window().maximize();
//        driver.get("https://saucedemo.com");
//        loginPage = new LoginPage(driver);
//    }

    @BeforeMethod
    public void configurar() {
        ChromeOptions options = new ChromeOptions();
        // Si se ejecuta en GitHub Actions (CI), activa modo sin pantalla
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.get("https://saucedemo.com");
        loginPage = new LoginPage(driver);
    }

    @Test
    public void validarLoginExitoso() {
        loginPage.iniciarSesion("standard_user", "secret_sauce");
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"), "El inicio de sesión falló");
    }

    @Test
    public void validarLoginFallido() {
        loginPage.iniciarSesion("usuario_invalido", "clave_mal");

        // Espera a que aparezca el banner de error y valida su texto
        String errorActual = loginPage.obtenerMensajeError();
        Assert.assertTrue(errorActual.contains("Username and password do not match"), "No apareció el mensaje esperado");
    }

    @AfterMethod
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }
}
