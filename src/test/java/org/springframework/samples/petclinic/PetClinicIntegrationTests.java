package org.springframework.samples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
class PetClinicIntegrationTests {

	@Test
	void welcomePageLoads() {
		given().when().get("/").then().statusCode(200).body(containsString("Welcome"));
	}

	@Test
	void findOwnersPageLoads() {
		given().when().get("/owners/find").then().statusCode(200).body(containsString("Find Owners"));
	}

	@Test
	void vetListPageLoads() {
		given().when().get("/vets.html").then().statusCode(200).body(containsString("Veterinarians"));
	}

	@Test
	void vetJsonEndpoint() {
		given().when().get("/vets").then().statusCode(200).body(containsString("Carter"));
	}

}
