package org.springframework.samples.petclinic;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.vet.VetRepository;

@QuarkusTest
class PetClinicIntegrationTests {

	@Inject
	VetRepository vets;

	@Test
	void findAll() {
		assertThat(vets.findAllVets()).isNotEmpty();
		assertThat(vets.findAllVets()).isNotEmpty(); // served from cache
	}

	@Test
	void ownerDetails() {
		given()
			.when().get("/owners/1")
			.then()
			.statusCode(200);
	}

	@Test
	void ownerList() {
		given()
			.when().get("/owners?lastName=")
			.then()
			.statusCode(200);
	}

}
