package com.bridgelabz.Contact_App;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class ContactApiRestAssuredTest {

    @BeforeEach
    void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    @Test
    void createContact_withValidData_returns201() {
        String requestBody = """
            {
              "firstName": "Arjun",
              "lastName": "Rao",
              "email": "arjun.restassured@email.com",
              "phone": "9111133335",
              "address": "7 Residency Road",
              "city": "Bengaluru",
              "state": "Karnataka",
              "country": "India"
            }
            """;

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/v1/contacts/create")
                .then()
                .statusCode(201)
                .body("firstName", equalTo("Arjun"))
                .body("email", equalTo("arjun.restassured@email.com"))
                .body("contactId", notNullValue());
    }

    @Test
    void getAllContacts_returnsOkAndAList() {
        given()
                .when()
                .get("/api/v1/contacts")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    void getContact_withValidId_afterCreating_returnsSameContact() {
        String requestBody = """
            {
              "firstName": "Sneha",
              "lastName": "Iyer",
              "email": "sneha.restassured@email.com",
              "phone": "9222244446",
              "address": "9 Lake View",
              "city": "Hyderabad",
              "state": "Telangana",
              "country": "India"
            }
            """;

        int newId =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/api/v1/contacts/create")
                        .then()
                        .statusCode(201)
                        .extract().path("contactId");

        given()
                .when()
                .get("/api/v1/contacts/" + newId)
                .then()
                .statusCode(200)
                .body("firstName", equalTo("Sneha"));
    }

    @Test
    void getContact_withNonExistentId_returns404WithCleanErrorBody() {
        given()
                .when()
                .get("/api/v1/contacts/999999")
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("message", containsString("999999"));
    }

    @Test
    void createContact_withBlankFirstName_returns400WithFieldErrors() {
        String requestBody = """
            {
              "firstName": "",
              "lastName": "Test",
              "email": "not-an-email",
              "phone": "abc",
              "address": "1 Test St",
              "city": "Mumbai",
              "state": "Maharashtra",
              "country": "India"
            }
            """;

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/v1/contacts/create")
                .then()
                .statusCode(400)
                .body("fieldErrors", hasSize(greaterThanOrEqualTo(3)))
                .body("fieldErrors.field", hasItems("firstName", "email", "phone"));
    }

    @Test
    void createContact_withDuplicateEmail_returns409() {
        String requestBody = """
            {
              "firstName": "Dup",
              "lastName": "RestAssured",
              "email": "dup.restassured@email.com",
              "phone": "9333355557",
              "address": "2 Test Rd",
              "city": "Delhi",
              "state": "Delhi",
              "country": "India"
            }
            """;

        // First creation succeeds
        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/v1/contacts/create")
                .then()
                .statusCode(201);

        // Second identical email -> 409, proving Step 8's handler is live in the running app
        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/v1/contacts/create")
                .then()
                .statusCode(409)
                .body("message", containsString("dup.restassured@email.com"));
    }

    @Test
    void patchContact_withOnlyPhoneField_updatesOnlyThatField() {
        String createBody = """
            {
              "firstName": "Patch",
              "lastName": "RestAssured",
              "email": "patch.restassured@email.com",
              "phone": "9444466668",
              "address": "3 Test Blvd",
              "city": "Chennai",
              "state": "Tamil Nadu",
              "country": "India"
            }
            """;

        int id =
                given()
                        .contentType("application/json")
                        .body(createBody)
                        .when()
                        .post("/api/v1/contacts/create")
                        .then()
                        .statusCode(201)
                        .extract().path("contactId");

        given()
                .contentType("application/json")
                .body("{ \"phone\": \"9777788889\" }")
                .when()
                .patch("/api/v1/contacts/" + id)
                .then()
                .statusCode(200)
                .body("phone", equalTo("9777788889"))
                .body("firstName", equalTo("Patch"));   // unchanged -- confirms partial update over real HTTP
    }

    @Test
    void deleteContact_removesItAndSubsequentGetReturns404() {
        String createBody = """
            {
              "firstName": "Delete",
              "lastName": "RestAssured",
              "email": "delete.restassured@email.com",
              "phone": "9555577779",
              "address": "4 Test Cir",
              "city": "Kolkata",
              "state": "West Bengal",
              "country": "India"
            }
            """;

        int id =
                given()
                        .contentType("application/json")
                        .body(createBody)
                        .when()
                        .post("/api/v1/contacts/create")
                        .then()
                        .statusCode(201)
                        .extract().path("contactId");

        given()
                .when()
                .delete("/api/v1/contacts/" + id)
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/api/v1/contacts/" + id)
                .then()
                .statusCode(404);
    }
}