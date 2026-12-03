package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AngularLoginPage;

public class AngularLoginTest {
    private WebDriver driver;
    private AngularLoginPage angularPage;

//    @BeforeMethod
//    public void configurar() {
//        driver = new ChromeDriver();
//        driver.manage().window().maximize();
//        driver.get("https://rahulshettyacademy.com/loginpagePractise/");
//        angularPage = new AngularLoginPage(driver);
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
        driver.get("https://rahulshettyacademy.com/loginpagePractise/");
        angularPage = new AngularLoginPage(driver);
    }


    // 1. Definimos la tabla de datos (Usuario, Contraseña, ¿Debe ser exitoso?)
    @DataProvider(name = "datosLogin")
    public Object[][] proveerDatos() {
        return new Object[][] {
                {"rahulshettyacademy", "Learning@830$3mK2", true},      // Caso válido
                {"rahulshettyacademy", "claveMala", false},    // Contraseña incorrecta
                {"usuarioInvalido", "learning", false}         // Usuario incorrecto
        };
    }

    // 2. Conectamos el Test con el DataProvider
    @Test(dataProvider = "datosLogin")
    public void probarMultiplesLogins(String usuario, String password, boolean esExitoso) {
        angularPage.iniciarSesion(usuario, password);

        if (esExitoso) {
            String titulo = angularPage.obtenerTituloDashboard();
            Assert.assertTrue(titulo.contains("ProtoCommerce"), "No ingresó a la tienda");
        } else {
            String error = angularPage.obtenerMensajeError();
            Assert.assertTrue(error.contains("Incorrect"), "No mostró el error esperado");
        }
    }

    @AfterMethod
    public void cerrar() {
        if (driver != null) {
            driver.quit();
        }
    }
}
