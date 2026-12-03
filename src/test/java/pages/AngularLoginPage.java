package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AngularLoginPage extends BasePage {

    // Localizadores adaptados a la estructura dinámica de Angular
    private By campoUsuario = By.id("username");
    private By campoPassword = By.id("password");
    private By botonLogin = By.id("signInBtn");
    private By mensajeError = By.cssSelector(".alert-danger");
    private By tituloDashboard = By.cssSelector("a.navbar-brand");

    public AngularLoginPage(WebDriver driver) {
        super(driver);
    }

    public void iniciarSesion(String usuario, String password) {
        escribir(campoUsuario, usuario);
        escribir(campoPassword, password);
        hacerClic(botonLogin);
    }

    public String obtenerTituloDashboard() {
        return obtenerTexto(tituloDashboard);
    }

    public String obtenerMensajeError() {
        return obtenerTexto(mensajeError);
    }
}
