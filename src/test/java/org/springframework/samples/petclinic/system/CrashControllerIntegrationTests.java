package org.springframework.samples.petclinic.system;

import static io.restassured.RestAssured.given;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CrashControllerIntegrationTests {

	@Test
	void triggerException() {
		given()
			.when().get("/oups")
			.then()
			.statusCode(500);
	}

}
