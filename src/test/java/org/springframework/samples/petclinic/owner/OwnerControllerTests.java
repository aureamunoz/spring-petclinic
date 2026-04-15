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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;

/**
 * Test class for {@link OwnerController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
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
		return george;
	}

	@BeforeEach
	void setup() {
		Owner george = george();
		given(this.owners.findByLastNameStartingWith(eq("Franklin"), anyInt(), anyInt()))
			.willReturn(List.of(george));
		given(this.owners.countByLastNameStartingWith(eq("Franklin"))).willReturn(1L);

		given(this.owners.findByIdOptional(TEST_OWNER_ID)).willReturn(Optional.of(george));
		Visit visit = new Visit();
		visit.setDate(LocalDate.now());
		george.getPet("Max").getVisits().add(visit);
	}

	@Test
	void initCreationForm() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/new")
			.then()
			.statusCode(200)
			.body(containsString("Owner"));
	}

	@Test
	void processCreationFormSuccess() {
		io.restassured.RestAssured.given()
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "123 Caramel Street")
			.formParam("city", "London")
			.formParam("telephone", "1316761638")
			.redirects()
			.follow(false)
			.when()
			.post("/owners/new")
			.then()
			.statusCode(303);
	}

	@Test
	void processCreationFormHasErrors() {
		io.restassured.RestAssured.given()
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("city", "London")
			.when()
			.post("/owners/new")
			.then()
			.statusCode(200);
	}

	@Test
	void initFindForm() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/find")
			.then()
			.statusCode(200);
	}

	@Test
	void processFindFormSuccess() {
		Owner other = new Owner();
		other.setId(2);
		other.setFirstName("Other");
		other.setLastName("Franklin");
		other.setAddress("123 Street");
		other.setCity("City");
		other.setTelephone("1234567890");

		given(this.owners.findByLastNameStartingWith(anyString(), anyInt(), anyInt()))
			.willReturn(List.of(george(), other));
		given(this.owners.countByLastNameStartingWith(anyString())).willReturn(2L);

		io.restassured.RestAssured.given()
			.queryParam("page", 1)
			.when()
			.get("/owners")
			.then()
			.statusCode(200);
	}

	@Test
	void processFindFormByLastName() {
		io.restassured.RestAssured.given()
			.queryParam("page", 1)
			.queryParam("lastName", "Franklin")
			.redirects()
			.follow(false)
			.when()
			.get("/owners")
			.then()
			.statusCode(303)
			.header("Location", containsString("/owners/" + TEST_OWNER_ID));
	}

	@Test
	void processFindFormNoOwnersFound() {
		given(this.owners.findByLastNameStartingWith(eq("Unknown Surname"), anyInt(), anyInt()))
			.willReturn(List.of());
		given(this.owners.countByLastNameStartingWith(eq("Unknown Surname"))).willReturn(0L);

		io.restassured.RestAssured.given()
			.queryParam("page", 1)
			.queryParam("lastName", "Unknown Surname")
			.when()
			.get("/owners")
			.then()
			.statusCode(200);
	}

	@Test
	void initUpdateOwnerForm() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("George"))
			.body(containsString("Franklin"));
	}

	@Test
	void processUpdateOwnerFormSuccess() {
		io.restassured.RestAssured.given()
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "123 Caramel Street")
			.formParam("city", "London")
			.formParam("telephone", "1616291589")
			.redirects()
			.follow(false)
			.when()
			.post("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processUpdateOwnerFormHasErrors() {
		io.restassured.RestAssured.given()
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "")
			.formParam("city", "London")
			.formParam("telephone", "")
			.when()
			.post("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void showOwner() {
		io.restassured.RestAssured.given()
			.when()
			.get("/owners/{ownerId}", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("George"))
			.body(containsString("Franklin"))
			.body(containsString("110 W. Liberty St."))
			.body(containsString("Madison"))
			.body(containsString("6085551023"));
	}

}
