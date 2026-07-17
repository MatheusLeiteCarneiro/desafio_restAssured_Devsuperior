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

public class ScoreControllerRA {

	private static String adminToken;

	private Map<String, Object> putScoreInstance;

	private static Integer existingMovieId, nonExistingMovieId;


	@BeforeAll
	static void beforeAll() throws JSONException {
		baseURI = "http://localhost:8080";
		String adminUser = "maria@gmail.com";
		String adminPassword = "123456";

		adminToken = TokenUtil.obtainAccessToken(adminUser, adminPassword);
	}

	@BeforeEach
	void setUp() {
		existingMovieId = 1;
		nonExistingMovieId = 999;

		putScoreInstance = new HashMap<>();
		putScoreInstance.put("movieId", existingMovieId);
		putScoreInstance.put("score", 4);

	}
	
	@Test
	public void saveScoreShouldReturnNotFoundWhenMovieIdDoesNotExist(){
		putScoreInstance.put("movieId", nonExistingMovieId);
		JSONObject scoreBody = new JSONObject(putScoreInstance);

		given()
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + adminToken)
				.body(scoreBody)
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.when()
				.put("/scores")
				.then()
				.statusCode(404)
				.body("error", equalTo("Recurso não encontrado"));
	}
	
	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenMissingMovieId(){
		putScoreInstance.remove("movieId");
		JSONObject scoreBody = new JSONObject(putScoreInstance);

		given()
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + adminToken)
				.body(scoreBody)
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.when()
				.put("/scores")
				.then()
				.statusCode(422)
				.body("errors.message", hasItem("Campo requerido"));
	}
	
	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenScoreIsLessThanZero(){
		putScoreInstance.put("score", -10);
		JSONObject scoreBody = new JSONObject(putScoreInstance);

		given()
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + adminToken)
				.body(scoreBody)
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.when()
				.put("/scores")
				.then()
				.statusCode(422)
				.body("errors.message", hasItem("Valor mínimo 0"));
	}
}
