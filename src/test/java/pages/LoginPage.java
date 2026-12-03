package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    // Localizadores
    private By campoUsuario = By.id("user-name");
    private By campoPassword = By.id("password");
    private By botonLogin = By.id("login-button");
    private By mensajeError = By.cssSelector("h3[data-test='error']");

    // Constructor que pasa el driver a BasePage
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // Acciones usando los métodos seguros con espera explícita
    public void iniciarSesion(String usuario, String password) {
        escribir(campoUsuario, usuario);
        escribir(campoPassword, password);
        hacerClic(botonLogin);
    }

    public String obtenerMensajeError() {
        return obtenerTexto(mensajeError);
    }
}

