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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

@QuarkusTest
class OwnerControllerTests {

	private static final int TEST_OWNER_ID = 1;

	@InjectMock
	OwnerRepository owners;

	private Owner george() {
		Owner george = new Owner();
		george.setId(TEST_OWNER_ID);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		Pet max = new Pet();
		PetType dog = new PetType();
		dog.setName("dog");
		max.setType(dog);
		max.setName("Max");
		max.setBirthDate(LocalDate.now());
		george.addPet(max);
		max.setId(1);
		Visit visit = new Visit();
		visit.setDate(LocalDate.now());
		max.getVisits().add(visit);
		return george;
	}

	@BeforeEach
	void setup() {
		Owner george = george();
		org.mockito.BDDMockito.given(this.owners.findByLastNameStartingWith(eq("Franklin"), anyInt(), anyInt()))
			.willReturn(List.of(george));
		org.mockito.BDDMockito.given(this.owners.countByLastNameStartingWith(eq("Franklin")))
			.willReturn(1L);
		org.mockito.BDDMockito.given(this.owners.findByIdOptional(TEST_OWNER_ID))
			.willReturn(Optional.of(george));
	}

	@Test
	void initCreationForm() {
		given()
			.when().get("/owners/new")
			.then()
			.statusCode(200)
			.body(containsString("Owner"));
	}

	@Test
	void processCreationFormSuccess() {
		given()
			.redirects().follow(false)
			.contentType("application/x-www-form-urlencoded")
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "123 Caramel Street")
			.formParam("city", "London")
			.formParam("telephone", "1316761638")
			.when().post("/owners/new")
			.then()
			.statusCode(303);
	}

	@Test
	void processCreationFormHasErrors() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("city", "London")
			.when().post("/owners/new")
			.then()
			.statusCode(200)
			.body(containsString("Owner"));
	}

	@Test
	void initFindForm() {
		given()
			.when().get("/owners/find")
			.then()
			.statusCode(200)
			.body(containsString("Find Owners"));
	}

	@Test
	void processFindFormSuccess() {
		Owner george = george();
		Owner other = new Owner();
		other.setId(2);
		other.setFirstName("Other");
		other.setLastName("Owner");
		other.setAddress("1 Main St");
		other.setCity("Anytown");
		other.setTelephone("1234567890");

		org.mockito.BDDMockito.given(this.owners.findByLastNameStartingWith(anyString(), anyInt(), anyInt()))
			.willReturn(List.of(george, other));
		org.mockito.BDDMockito.given(this.owners.countByLastNameStartingWith(anyString()))
			.willReturn(2L);

		given()
			.when().get("/owners?page=1")
			.then()
			.statusCode(200)
			.body(containsString("Owners"));
	}

	@Test
	void processFindFormByLastName() {
		given()
			.redirects().follow(false)
			.when().get("/owners?page=1&lastName=Franklin")
			.then()
			.statusCode(303)
			.header("Location", containsString("/owners/" + TEST_OWNER_ID));
	}

	@Test
	void processFindFormNoOwnersFound() {
		org.mockito.BDDMockito.given(
				this.owners.findByLastNameStartingWith(eq("Unknown Surname"), anyInt(), anyInt()))
			.willReturn(List.of());
		org.mockito.BDDMockito.given(this.owners.countByLastNameStartingWith(eq("Unknown Surname")))
			.willReturn(0L);

		given()
			.when().get("/owners?page=1&lastName=Unknown Surname")
			.then()
			.statusCode(200)
			.body(containsString("has not been found"));
	}

	@Test
	void initUpdateOwnerForm() {
		given()
			.when().get("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("George"))
			.body(containsString("Franklin"))
			.body(containsString("110 W. Liberty St."))
			.body(containsString("Madison"))
			.body(containsString("6085551023"));
	}

	@Test
	void processUpdateOwnerFormSuccess() {
		given()
			.redirects().follow(false)
			.contentType("application/x-www-form-urlencoded")
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "123 Caramel Street")
			.formParam("city", "London")
			.formParam("telephone", "1616291589")
			.when().post("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processUpdateOwnerFormHasErrors() {
		given()
			.contentType("application/x-www-form-urlencoded")
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "")
			.formParam("telephone", "")
			.when().post("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Owner"));
	}

	@Test
	void showOwner() {
		given()
			.when().get("/owners/{ownerId}", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("George"))
			.body(containsString("Franklin"))
			.body(containsString("110 W. Liberty St."))
			.body(containsString("Madison"))
			.body(containsString("6085551023"));
	}

}
