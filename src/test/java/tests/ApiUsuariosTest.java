package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class ApiUsuariosTest {

    @BeforeClass
    public void configurarBaseUri() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    public void validarObtenerUsuarioGET() {
        // 1. Enviamos petición GET a /users/1
        Response respuesta = given()
                .when()
                .get("/users/1")
                .then()
                .extract().response();

        // 2. Validamos el código HTTP 200 (OK) y los datos del JSON
        Assert.assertEquals(respuesta.getStatusCode(), 200, "El código de estado no es 200");

        String nombre = respuesta.jsonPath().getString("name");
        String email = respuesta.jsonPath().getString("email");

        Assert.assertEquals(nombre, "Leanne Graham");
        Assert.assertTrue(email.contains("@"), "El correo no tiene formato válido");
    }

    @Test
    public void validarCrearPostPOST() {
        String cuerpoJson = """
                {
                    "title": "Prueba QA Automatizada",
                    "body": "Validando API con Rest Assured",
                    "userId": 1
                }
                """;

        // Enviamos petición POST con JSON y validamos código 201 (Created)
        Response respuesta = given()
                .contentType(ContentType.JSON)
                .body(cuerpoJson)
                .when()
                .post("/posts")
                .then()
                .extract().response();

        Assert.assertEquals(respuesta.getStatusCode(), 201, "No se creó el recurso");
        Assert.assertEquals(respuesta.jsonPath().getString("title"), "Prueba QA Automatizada");
    }
}
