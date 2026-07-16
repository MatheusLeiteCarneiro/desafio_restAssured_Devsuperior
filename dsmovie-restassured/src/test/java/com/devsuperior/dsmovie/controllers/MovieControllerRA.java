package com.devsuperior.dsmovie.controllers;


import com.devsuperior.dsmovie.tests.TokenUtil;
import io.restassured.http.ContentType;
import org.json.JSONException;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class MovieControllerRA {

    private static String adminToken, clientToken, invalidToken;
    private static Integer existingId, nonExistingId;

    private Map<String, Object> postMovieInstance;

    @BeforeAll
    static void beforeAll() throws JSONException {
        baseURI = "http://localhost:8080";
        String adminUser = "maria@gmail.com";
        String adminPassword = "123456";
        String clientUser = "alex@gmail.com";
        String clientPassword = "123456";

        adminToken = TokenUtil.obtainAccessToken(adminUser, adminPassword);
        clientToken = TokenUtil.obtainAccessToken(clientUser, clientPassword);
        invalidToken = adminToken + "xpto";
    }

    @BeforeEach
    void setUp() {
        existingId = 1;
        nonExistingId = 999;

        postMovieInstance = new HashMap<>();
        postMovieInstance.put("title", "Test Movie");
        postMovieInstance.put("score", 0.0F);
        postMovieInstance.put("count", 0);
        postMovieInstance.put("image", "https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg");

    }

    @Test
    void findAllShouldReturnOkWhenMovieNoArgumentsGiven() {
        given()
                .get("/movies")
                .then()
                .statusCode(200)
                .body("content", not(empty()))
        ;
    }

    @Test
    void findAllShouldReturnPagedMoviesWhenMovieTitleParamIsNotEmpty() {
        given()
                .get("/movies?title={movieTitle}", "Venom")
                .then()
                .statusCode(200)
                .body("content", not(empty()))
                .body("content.title[0]", equalTo("Venom: Tempo de Carnificina"))
                .body("content.id[0]", is(2))
                .body("content.count[0]", is(3))
                .body("content.image[0]", equalTo("https://www.themoviedb.org/t/p/w533_and_h300_bestv2/vIgyYkXkg6NC2whRbYjBD7eb3Er.jpg"))
                .body("content.score[0]", is(3.3F))
        ;
    }

    @Test
    void findByIdShouldReturnMovieWhenIdExists() {
        given()
                .get("/movies/{existingId}", existingId)
                .then()
                .statusCode(200)
                .body("id", is(existingId))
                .body("title", equalTo("The Witcher"))
                .body("count", is(2))
                .body("image", equalTo("https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg"))
                .body("score", is(4.5F))
        ;
    }

    @Test
    void findByIdShouldReturnNotFoundWhenIdDoesNotExist() {
        given()
                .get("/movies/{existingId}", nonExistingId)
                .then()
                .statusCode(404)
                .body("status", is(404))
                .body("error", equalTo("Recurso não encontrado"))
                .body("path", equalTo("/movies/" + nonExistingId))
        ;
    }

    @Test
    void insertShouldReturnUnprocessableEntityWhenAdminLoggedAndBlankTitle() {
        postMovieInstance.put("title", "  ");
        JSONObject newMovie = new JSONObject(postMovieInstance);

        given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(newMovie)
                .accept(ContentType.JSON)
                .when()
                .post("/movies")
                .then()
                .statusCode(422)
                .body("error", equalTo("Dados inválidos"))
                .body("errors.message", hasItem("Campo requerido"));
    }

    @Test
    void insertShouldReturnForbiddenWhenClientLogged(){
        JSONObject newMovie = new JSONObject(postMovieInstance);

        given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + clientToken)
                .contentType(ContentType.JSON)
                .body(newMovie)
                .accept(ContentType.JSON)
                .when()
                .post("/movies")
                .then()
                .statusCode(403);
    }

    @Test
    void insertShouldReturnUnauthorizedWhenInvalidToken(){
        JSONObject newMovie = new JSONObject(postMovieInstance);

        given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + invalidToken)
                .contentType(ContentType.JSON)
                .body(newMovie)
                .accept(ContentType.JSON)
                .when()
                .post("/movies")
                .then()
                .statusCode(401);
    }
}
