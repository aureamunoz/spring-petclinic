package org.springframework.samples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
public class PetClinicIntegrationTests {

	@Test
	void ownerDetails() {
		given()
			.when().get("/owners/1")
			.then()
			.statusCode(200)
			.body(containsString("George"));
	}

	@Test
	void ownerList() {
		given()
			.queryParam("lastName", "")
			.when().get("/owners")
			.then()
			.statusCode(200);
	}

}
