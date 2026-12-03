package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        // Configura una espera máxima de 10 segundos
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Espera a que el elemento sea visible antes de escribir
    protected void escribir(By localizador, String texto) {
        WebElement elemento = wait.until(ExpectedConditions.visibilityOfElementLocated(localizador));
        elemento.clear();
        elemento.sendKeys(texto);
    }

    // Espera a que el elemento se pueda cliquear antes de hacer clic
    protected void hacerClic(By localizador) {
        WebElement elemento = wait.until(ExpectedConditions.elementToBeClickable(localizador));
        elemento.click();
    }

    // Espera y obtiene el texto de un elemento (útil para mensajes de error)
    protected String obtenerTexto(By localizador) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(localizador)).getText();
    }
}
