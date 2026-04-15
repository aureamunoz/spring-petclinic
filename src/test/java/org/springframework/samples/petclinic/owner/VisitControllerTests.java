package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.mockito.BDDMockito.given;

/**
 * Test class for {@link VisitController}
 *
 * @author Colin But
 * @author Wick Dynex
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
		owner.setId(TEST_OWNER_ID);
		owner.setFirstName("Test");
		owner.setLastName("Owner");
		owner.setAddress("123 Street");
		owner.setCity("City");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		owner.addPet(pet);
		pet.setId(TEST_PET_ID);
		pet.setName("TestPet");
		given(this.owners.findByIdOptional(TEST_OWNER_ID)).willReturn(Optional.of(owner));
	}

	@Test
	void initNewVisitForm() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void processNewVisitFormSuccess() {
		io.restassured.RestAssured.given()
			.formParam("date", "2025-01-15")
			.formParam("description", "Visit Description")
			.redirects()
			.follow(false)
			.when()
			.post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processNewVisitFormHasErrors() {
		io.restassured.RestAssured.given()
			.formParam("date", "2025-01-15")
			.when()
			.post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200);
	}

}