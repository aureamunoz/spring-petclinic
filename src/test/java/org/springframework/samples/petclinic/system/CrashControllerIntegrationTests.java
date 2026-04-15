package org.springframework.samples.petclinic.system;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

/**
 * Integration Test for {@link CrashController}.
 *
 * @author Alex Lutz
 */
@QuarkusTest
class CrashControllerIntegrationTests {

	@Test
	void triggerException() {
		given().when().get("/oups").then().statusCode(500);
	}

}