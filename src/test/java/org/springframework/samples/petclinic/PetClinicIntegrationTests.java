package org.springframework.samples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.vet.VetRepository;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
public class PetClinicIntegrationTests {

	@Inject
	VetRepository vets;

	@Test
	void findAll() {
		vets.findAllVets();
		vets.findAllVets(); // served from cache
	}

	@Test
	void ownerDetails() {
		given().when().get("/owners/1").then().statusCode(200);
	}

	@Test
	void ownerList() {
		given().queryParam("lastName", "").when().get("/owners").then().statusCode(200);
	}

}