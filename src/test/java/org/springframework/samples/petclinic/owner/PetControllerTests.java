package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;

/**
 * Test class for the {@link PetController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@QuarkusTest
class PetControllerTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@InjectMock
	OwnerRepository owners;

	@InjectMock
	PetTypeRepository types;

	private PetType hamster;

	@BeforeEach
	void setup() {
		hamster = new PetType();
		hamster.setId(3);
		hamster.setName("hamster");
		given(this.types.findPetTypes()).willReturn(List.of(hamster));
		given(this.types.findById(3)).willReturn(hamster);

		Owner owner = new Owner();
		owner.setId(TEST_OWNER_ID);
		owner.setFirstName("Test");
		owner.setLastName("Owner");
		owner.setAddress("123 Street");
		owner.setCity("City");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		Pet dog = new Pet();
		owner.addPet(pet);
		owner.addPet(dog);
		pet.setId(TEST_PET_ID);
		dog.setId(TEST_PET_ID + 1);
		pet.setName("petty");
		dog.setName("doggy");
		PetType petType = new PetType();
		petType.setId(1);
		petType.setName("dog");
		pet.setType(petType);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		dog.setType(petType);
		dog.setBirthDate(LocalDate.of(2020, 6, 1));
		given(this.owners.findByIdOptional(TEST_OWNER_ID)).willReturn(Optional.of(owner));
	}

	@Test
	void initCreationForm() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

	@Test
	void processCreationFormSuccess() {
		io.restassured.RestAssured.given()
			.formParam("name", "Betty")
			.formParam("type", String.valueOf(hamster.getId()))
			.formParam("birthDate", "2015-02-12")
			.redirects()
			.follow(false)
			.when()
			.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processCreationFormWithBlankName() {
		io.restassured.RestAssured.given()
			.formParam("name", "  ")
			.formParam("type", String.valueOf(hamster.getId()))
			.formParam("birthDate", "2015-02-12")
			.when()
			.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void processCreationFormWithDuplicateName() {
		io.restassured.RestAssured.given()
			.formParam("name", "petty")
			.formParam("type", String.valueOf(hamster.getId()))
			.formParam("birthDate", "2015-02-12")
			.when()
			.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void processCreationFormWithMissingPetType() {
		io.restassured.RestAssured.given()
			.formParam("name", "Betty")
			.formParam("birthDate", "2015-02-12")
			.when()
			.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void processCreationFormWithFutureBirthDate() {
		String futureBirthDate = LocalDate.now().plusMonths(1).toString();

		io.restassured.RestAssured.given()
			.formParam("name", "Betty")
			.formParam("type", String.valueOf(hamster.getId()))
			.formParam("birthDate", futureBirthDate)
			.when()
			.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void initUpdateForm() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200)
			.body(containsString("Pet"));
	}

	@Test
	void processUpdateFormSuccess() {
		io.restassured.RestAssured.given()
			.formParam("name", "Betty")
			.formParam("type", String.valueOf(hamster.getId()))
			.formParam("birthDate", "2015-02-12")
			.redirects()
			.follow(false)
			.when()
			.post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processUpdateFormWithBlankName() {
		io.restassured.RestAssured.given()
			.formParam("name", "  ")
			.formParam("type", String.valueOf(hamster.getId()))
			.formParam("birthDate", "2015-02-12")
			.when()
			.post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(200);
	}

}
