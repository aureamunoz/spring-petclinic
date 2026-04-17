package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
class VisitControllerTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@InjectMock
	OwnerRepository owners;

	@BeforeEach
	void init() {
		Owner owner = new Owner();
		owner.setId(TEST_OWNER_ID);
		owner.setFirstName("Test");
		owner.setLastName("Owner");
		owner.setAddress("1 Main St");
		owner.setCity("Anytown");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("TestPet");
		PetType type = new PetType();
		type.setName("dog");
		pet.setType(type);
		owner.addPet(pet);
		pet.setId(TEST_PET_ID);
		org.mockito.BDDMockito.given(this.owners.findByIdOptional(TEST_OWNER_ID)).willReturn(Optional.of(owner));
	}

	@Test
	void initNewVisitForm() {
		given()
			.when().get("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("New Visit"));
	}

	@Test
	void processNewVisitFormSuccess() {
		given()
			.redirects().follow(false)
			.contentType("application/x-www-form-urlencoded")
			.formParam("date", "2024-01-15")
			.formParam("description", "Visit Description")
			.when().post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processNewVisitFormHasErrors() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("date", "2024-01-15")
			.when().post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("New Visit"));
	}

}
