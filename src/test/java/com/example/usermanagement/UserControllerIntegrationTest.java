package com.example.usermanagement;

import com.example.usermanagement.repository.UserRepository;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository repository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/users";
        repository.deleteAll();
    }

    @Test
    void createRetrieveFilterUpdateAndDeleteUser() {
        int id = given()
                .contentType("application/json")
                .body(Map.of("name", "Alice", "email", "Alice@Example.com", "role", "Admin"))
                .when().post()
                .then().statusCode(201)
                .body("name", equalTo("Alice"))
                .extract().path("id");

        given().when().get("/{id}", id)
                .then().statusCode(200)
                .body("email", equalTo("Alice@Example.com"));

        given().queryParam("role", "Admin")
                .when().get()
                .then().statusCode(200)
                .body("", hasSize(1));

        given()
                .contentType("application/json")
                .body(Map.of("name", "Alice Smith"))
                .when().patch("/{id}", id)
                .then().statusCode(200)
                .body("name", equalTo("Alice Smith"))
                .body("role", equalTo("Admin"));

        given().when().delete("/{id}", id)
                .then().statusCode(204);

        given().when().get("/{id}", id)
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("fieldErrors", equalTo(null));
    }

    @Test
    void rejectsInvalidCreateAndDuplicateEmail() {
        given()
                .contentType("application/json")
                .body(Map.of("name", "A", "email", "invalid", "role", "A"))
                .when().post()
                .then().statusCode(400)
                .body("fieldErrors", hasSize(3));

        Map<String, Object> body = Map.of("name", "Bob", "email", "bob@example.com", "role", "User");
        given().contentType("application/json").body(body).when().post().then().statusCode(201);
        given().contentType("application/json").body(body).when().post().then().statusCode(409);
    }

    @Test
    void rejectsEmptyPatchAndMissingUser() {
        given()
                .contentType("application/json")
                .body(Map.of())
                .when().patch("/999")
                .then().statusCode(404);

        int id = given()
                .contentType("application/json")
                .body(Map.of("name", "Carol", "email", "carol@example.com", "role", "User"))
                .when().post()
                .then().extract().path("id");

        given()
                .contentType("application/json")
                .body(Map.of())
                .when().patch("/{id}", id)
                .then().statusCode(400)
                .body("message", equalTo("At least one supported field must be supplied"));
    }

    @Test
    void getAllReturnsAllUsersAndUnknownPropertiesReturnBadRequest() {
        given().contentType("application/json")
                .body(Map.of("name", "Dave", "email", "dave@example.com", "role", "Admin"))
                .when().post().then().statusCode(201);

        given().contentType("application/json")
                .body(Map.of("name", "Eve", "email", "eve@example.com", "role", "User"))
                .when().post().then().statusCode(201);

        given().when().get()
                .then().statusCode(200)
                .body("", hasSize(2));

        given().contentType("application/json")
                .body(Map.of("name", "Eve", "email", "eve@example.com", "role", "User", "unknown", "value"))
                .when().post()
                .then().statusCode(400);
    }

    @Test
    void patchRejectsDuplicateEmailAndUpdatesEmailAndRole() {
        int firstId = given().contentType("application/json")
                .body(Map.of("name", "First", "email", "first@example.com", "role", "Admin"))
                .when().post().then().statusCode(201).extract().path("id");

        int secondId = given().contentType("application/json")
                .body(Map.of("name", "Second", "email", "second@example.com", "role", "User"))
                .when().post().then().statusCode(201).extract().path("id");

        given().contentType("application/json")
                .body(Map.of("email", "FIRST@Example.com"))
                .when().patch("/{id}", secondId)
                .then().statusCode(409);

        given().contentType("application/json")
                .body(Map.of("email", "updated@example.com", "role", "Operator"))
                .when().patch("/{id}", secondId)
                .then().statusCode(200)
                .body("email", equalTo("updated@example.com"))
                .body("role", equalTo("Operator"));

        given().when().get("/{id}", firstId)
                .then().statusCode(200)
                .body("email", equalTo("first@example.com"));
    }

    @Test
    void deleteMissingUserAndFilterWithNoExactMatches() {
        given().when().delete("/999")
                .then().statusCode(404)
                .body("status", equalTo(404));

        given().contentType("application/json")
                .body(Map.of("name", "Grace", "email", "grace@example.com", "role", "Admin"))
                .when().post().then().statusCode(201);

        given().queryParam("role", "admin")
                .when().get()
                .then().statusCode(200)
                .body("", hasSize(0));
    }

    @Test
    void rejectsInvalidPathIdTypes() {
        given().when().get("/not-a-number")
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("id"));

        given().contentType("application/json")
                .body(Map.of("name", "Alice"))
                .when().patch("/not-a-number")
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("id"));

        given().when().delete("/not-a-number")
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("id"));
    }

    @Test
    void validatesNameAndRoleBoundaries() {
        given().contentType("application/json")
                .body(Map.of("name", "A", "email", "shortname@example.com", "role", "A"))
                .when().post()
                .then().statusCode(400)
                .body("fieldErrors", hasSize(2));

        given().contentType("application/json")
                .body(Map.of(
                        "name", "N".repeat(101),
                        "email", "longname@example.com",
                        "role", "R".repeat(51)))
                .when().post()
                .then().statusCode(400)
                .body("fieldErrors", hasSize(2));

        given().contentType("application/json")
                .body(Map.of(
                        "name", "N".repeat(100),
                        "email", "boundaries@example.com",
                        "role", "R".repeat(50)))
                .when().post()
                .then().statusCode(201);
    }

    @Test
    void rejectsBlankAndWhitespaceOnlyPatchFields() {
        int id = given().contentType("application/json")
                .body(Map.of("name", "Valid Name", "email", "valid@example.com", "role", "ValidRole"))
                .when().post().then().statusCode(201).extract().path("id");

        given().contentType("application/json")
                .body(Map.of("email", ""))
                .when().patch("/{id}", id)
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("email"));

        given().contentType("application/json")
                .body(Map.of("email", "   "))
                .when().patch("/{id}", id)
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("email"));

        given().contentType("application/json")
                .body(Map.of("name", "   "))
                .when().patch("/{id}", id)
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("name"));

        given().contentType("application/json")
                .body(Map.of("role", "   "))
                .when().patch("/{id}", id)
                .then().statusCode(400)
                .body("fieldErrors[0].field", equalTo("role"));
    }

    @Test
    void concurrentDuplicateCreateRequestsReturnOneSuccessAndOneConflict() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        java.util.concurrent.Callable<Integer> create = () -> {
            start.await();
            return given()
                    .contentType("application/json")
                    .body(Map.of("name", "Concurrent", "email", "race@example.com", "role", "User"))
                    .when().post()
                    .then().extract().statusCode();
        };

        Future<Integer> first = executor.submit(create);
        Future<Integer> second = executor.submit(create);
        start.countDown();

        int firstStatus = first.get();
        int secondStatus = second.get();
        executor.shutdown();

        org.hamcrest.MatcherAssert.assertThat(firstStatus == 201 || firstStatus == 409, equalTo(true));
        org.hamcrest.MatcherAssert.assertThat(secondStatus == 201 || secondStatus == 409, equalTo(true));
        org.hamcrest.MatcherAssert.assertThat(
                firstStatus == 201 && secondStatus == 409 || firstStatus == 409 && secondStatus == 201,
                equalTo(true));
    }
}
