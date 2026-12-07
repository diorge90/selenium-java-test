package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import listeners.TestListener;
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

        // Adjunta el JSON formateado al reporte HTML antes de validar
        TestListener.adjuntarJsonEnReporte("Respuesta GET /users/1 (Status: " + respuesta.getStatusCode() + ")", respuesta.asPrettyString());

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

        // Adjunta el JSON formateado al reporte HTML antes de validar
        TestListener.adjuntarJsonEnReporte("Respuesta POST /posts (Status: " + respuesta.getStatusCode() + ")", respuesta.asPrettyString());

        Assert.assertEquals(respuesta.getStatusCode(), 201, "No se creó el recurso");
        Assert.assertEquals(respuesta.jsonPath().getString("title"), "Prueba QA Automatizada");
    }

    @Test
    public void validarActualizarPostPUT() {
        String cuerpoActualizado = """
                {
                    "id": 1,
                    "title": "Titulo Actualizado QA",
                    "body": "Contenido modificado con PUT",
                    "userId": 1
                }
                """;

        Response respuesta = given()
                .contentType(ContentType.JSON)
                .body(cuerpoActualizado)
                .when()
                .put("/posts/1")
                .then()
                .extract().response();

        TestListener.adjuntarJsonEnReporte("Respuesta PUT /posts/1 (Status: " + respuesta.getStatusCode() + ")", respuesta.asPrettyString());

        Assert.assertEquals(respuesta.getStatusCode(), 200, "No se actualizó el recurso");
        Assert.assertEquals(respuesta.jsonPath().getString("title"), "Titulo Actualizado QA");
    }

    @Test
    public void validarEliminarPostDELETE() {
        Response respuesta = given()
                .when()
                .delete("/posts/1")
                .then()
                .extract().response();

        TestListener.adjuntarJsonEnReporte("Respuesta DELETE /posts/1 (Status: " + respuesta.getStatusCode() + ")", respuesta.asPrettyString());

        Assert.assertEquals(respuesta.getStatusCode(), 200, "No se eliminó el recurso");
    }

    @Test
    public void validarPeticionConTokenBearer() {
        String tokenSimulado = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.tokenDePruebaQA";

        Response respuesta = given()
                .header("Authorization", "Bearer " + tokenSimulado)
                .contentType(ContentType.JSON)
                .when()
                .get("/users/2")
                .then()
                .extract().response();

        TestListener.adjuntarJsonEnReporte("Respuesta GET /users/2 con Token (Status: " + respuesta.getStatusCode() + ")", respuesta.asPrettyString());

        Assert.assertEquals(respuesta.getStatusCode(), 200);
        Assert.assertEquals(respuesta.jsonPath().getString("name"), "Ervin Howell");
    }


}
