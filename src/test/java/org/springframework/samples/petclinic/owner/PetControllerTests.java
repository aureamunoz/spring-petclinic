package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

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
		org.mockito.BDDMockito.given(this.types.findPetTypes()).willReturn(List.of(cat));
		org.mockito.BDDMockito.given(this.types.findById(3)).willReturn(cat);

		Owner owner = new Owner();
		owner.setId(TEST_OWNER_ID);
		owner.setFirstName("Test");
		owner.setLastName("Owner");
		owner.setAddress("1 Main St");
		owner.setCity("Anytown");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		Pet dog = new Pet();
		owner.addPet(pet);
		owner.addPet(dog);
		pet.setId(TEST_PET_ID);
		dog.setId(TEST_PET_ID + 1);
		pet.setName("petty");
		dog.setName("doggy");
		org.mockito.BDDMockito.given(this.owners.findByIdOptional(TEST_OWNER_ID)).willReturn(Optional.of(owner));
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
			.contentType("application/x-www-form-urlencoded")
			.formParam("name", "Betty")
			.formParam("type", "3")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processCreationFormWithBlankName() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("name", "  ")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

	@Test
	void processCreationFormWithDuplicateName() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("name", "petty")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

	@Test
	void processCreationFormWithMissingPetType() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("name", "Betty")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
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
			.contentType("application/x-www-form-urlencoded")
			.formParam("name", "Betty")
			.formParam("type", "3")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processUpdateFormWithBlankName() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("name", "  ")
			.formParam("birthDate", "2015-02-12")
			.when().post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

}
