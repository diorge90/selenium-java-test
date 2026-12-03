package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {
    private WebDriver driver;

    // 1. Localizadores de los elementos de la pantalla
    private By campoUsuario = By.id("user-name");
    private By campoPassword = By.id("password");
    private By botonLogin = By.id("login-button");

    // 2. Constructor que recibe el navegador desde el test
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // 3. Acciones que el usuario puede hacer en esta página
    public void iniciarSesion(String usuario, String password) {
        driver.findElement(campoUsuario).sendKeys(usuario);
        driver.findElement(campoPassword).sendKeys(password);
        driver.findElement(botonLogin).click();
    }
}
