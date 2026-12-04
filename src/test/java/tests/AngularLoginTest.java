package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AngularLoginPage;

public class AngularLoginTest extends BaseTest {
    private AngularLoginPage angularPage;


    @BeforeMethod
    public void configurar() {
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


}
