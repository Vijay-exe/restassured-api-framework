package com.apiframework.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import com.apiframework.base.BaseTest;
import com.apiframework.models.UserPayload;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class UserApiTest extends BaseTest {

    private static int createdUserId;

    // ── TEST 1: Create a new user ──────────────────────────────
    @Test(priority = 1)
    public void testCreateUser() {

        UserPayload payload = new UserPayload("Vijay", "SDET");

        Response response = given()
                .spec(requestSpec)
                .body(payload)
                .when()
                .post("/api/users")
                .then()
                .spec(responseSpec)
                .extract()
                .response();

        // Assertions
        Assert.assertEquals(response.statusCode(), 201,
                "Status code should be 201");
        Assert.assertEquals(response.jsonPath().getString("name"), "Vijay",
                "Name should match");
        Assert.assertEquals(response.jsonPath().getString("job"), "SDET",
                "Job should match");
        Assert.assertNotNull(response.jsonPath().getString("id"),
                "ID should not be null");
        Assert.assertNotNull(response.jsonPath().getString("createdAt"),
                "createdAt should not be null");

        createdUserId = response.jsonPath().getInt("id");
        System.out.println("Created User ID: " + createdUserId);

        // JSON Schema Validation
        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("create-user-schema.json"));

        System.out.println("Schema validation passed!");
    }

    // ── TEST 2: Get a user ─────────────────────────────────────
    @Test(priority = 2)
    public void testGetUser() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/api/users/2")
                .then()
                .spec(responseSpec)
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200");
        Assert.assertNotNull(response.jsonPath().getString("data.id"),
                "User ID should exist");
        Assert.assertNotNull(response.jsonPath().getString("data.email"),
                "Email should exist");
        Assert.assertNotNull(response.jsonPath().getString("data.first_name"),
                "First name should exist");

        System.out.println("User email: " +
                response.jsonPath().getString("data.email"));
    }

    // ── TEST 3: Update a user ──────────────────────────────────
    @Test(priority = 3)
    public void testUpdateUser() {

        UserPayload updatedPayload = new UserPayload("Vijay Ojha", "Senior SDET");

        Response response = given()
                .spec(requestSpec)
                .body(updatedPayload)
                .when()
                .put("/api/users/2")
                .then()
                .spec(responseSpec)
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), 200,
                "Status code should be 200");
        Assert.assertEquals(response.jsonPath().getString("name"),
                "Vijay Ojha", "Updated name should match");
        Assert.assertEquals(response.jsonPath().getString("job"),
                "Senior SDET", "Updated job should match");
        Assert.assertNotNull(response.jsonPath().getString("updatedAt"),
                "updatedAt should not be null");
    }

    // ── TEST 4: Delete a user ──────────────────────────────────
    @Test(priority = 4)
    public void testDeleteUser() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .delete("/api/users/2")
                .then()
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), 204,
                "Status code should be 204 No Content");

        System.out.println("User deleted successfully");
    }

    // ── TEST 5: Get non-existent user ──────────────────────────
    @Test(priority = 5)
    public void testGetNonExistentUser() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/api/users/9999")
                .then()
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), 404,
                "Status code should be 404 for non-existent user");

        System.out.println("404 correctly returned for missing user");
    }
}