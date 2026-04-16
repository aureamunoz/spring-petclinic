package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;

/**
 * Test class for {@link VisitController}
 */
@QuarkusTest
class VisitControllerTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@InjectMock
	OwnerRepository owners;

	@BeforeEach
	void init() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		owner.addPet(pet);
		pet.setId(TEST_PET_ID);
		when(owners.findOwnerById(TEST_OWNER_ID)).thenReturn(Optional.of(owner));
	}

	@Test
	void initNewVisitForm() {
		given()
			.when().get("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("Visit"));
	}

	@Test
	void processNewVisitFormSuccess() {
		given()
			.redirects().follow(false)
			.formParam("date", "2024-01-15")
			.formParam("description", "Visit Description")
			.when().post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processNewVisitFormHasErrors() {
		given()
			.formParam("date", "2024-01-15")
			.when().post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("must not be blank"));
	}

}
