package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.when;

/**
 * Test class for the {@link PetController}
 */
@QuarkusTest
class PetControllerTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@InjectMock
	OwnerRepository owners;

	@InjectMock
	PetTypeRepository types;

	@BeforeEach
	void setup() {
		PetType cat = new PetType();
		cat.setId(3);
		cat.setName("hamster");
		when(types.findPetTypes()).thenReturn(List.of(cat));

		Owner owner = new Owner();
		Pet pet = new Pet();
		Pet dog = new Pet();
		owner.addPet(pet);
		owner.addPet(dog);
		pet.setId(TEST_PET_ID);
		dog.setId(TEST_PET_ID + 1);
		pet.setName("petty");
		dog.setName("doggy");
		when(owners.findOwnerById(TEST_OWNER_ID)).thenReturn(Optional.of(owner));
	}

	@Test
	void initCreationForm() {
		given()
			.when().get("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

	@Test
	void processCreationFormSuccess() {
		given()
			.redirects().follow(false)
			.formParam("name", "Betty")
			.formParam("type", "hamster")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processCreationFormWithBlankName() {
		given()
			.formParam("name", "  ")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("required"));
	}

	@Test
	void initUpdateForm() {
		given()
			.when().get("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

	@Test
	void processUpdateFormSuccess() {
		given()
			.redirects().follow(false)
			.formParam("name", "Betty")
			.formParam("type", "hamster")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

}
