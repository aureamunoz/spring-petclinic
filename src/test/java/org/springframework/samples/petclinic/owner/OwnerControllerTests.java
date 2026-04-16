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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.when;

/**
 * Test class for {@link OwnerController}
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
		when(owners.findByLastNameStartingWith(eq("Franklin"), anyInt(), anyInt()))
			.thenReturn(new PageResult<>(List.of(george), 1, 1, 1));
		when(owners.findOwnerById(TEST_OWNER_ID)).thenReturn(Optional.of(george));
		Visit visit = new Visit();
		visit.setDate(LocalDate.now());
		george.getPet("Max").getVisits().add(visit);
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
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("city", "London")
			.when().post("/owners/new")
			.then()
			.statusCode(200)
			.body(containsString("must not be blank"));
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
		other.setAddress("Addr");
		other.setCity("City");
		other.setTelephone("1234567890");
		when(owners.findByLastNameStartingWith(anyString(), anyInt(), anyInt()))
			.thenReturn(new PageResult<>(List.of(george, other), 1, 1, 2));

		given()
			.queryParam("page", 1)
			.when().get("/owners")
			.then()
			.statusCode(200)
			.body(containsString("Owners"));
	}

	@Test
	void processFindFormByLastName() {
		Owner george = george();
		when(owners.findByLastNameStartingWith(eq("Franklin"), anyInt(), anyInt()))
			.thenReturn(new PageResult<>(List.of(george), 1, 1, 1));

		given()
			.redirects().follow(false)
			.queryParam("page", 1)
			.queryParam("lastName", "Franklin")
			.when().get("/owners")
			.then()
			.statusCode(303);
	}

	@Test
	void processFindFormNoOwnersFound() {
		when(owners.findByLastNameStartingWith(eq("Unknown Surname"), anyInt(), anyInt()))
			.thenReturn(new PageResult<>(List.of(), 1, 0, 0));

		given()
			.queryParam("page", 1)
			.queryParam("lastName", "Unknown Surname")
			.when().get("/owners")
			.then()
			.statusCode(200)
			.body(containsString("not found"));
	}

	@Test
	void initUpdateOwnerForm() {
		given()
			.when().get("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Franklin"));
	}

	@Test
	void processUpdateOwnerFormSuccess() {
		given()
			.redirects().follow(false)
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
	void showOwner() {
		given()
			.when().get("/owners/{ownerId}", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("Franklin"))
			.body(containsString("George"))
			.body(containsString("110 W. Liberty St."))
			.body(containsString("Madison"))
			.body(containsString("6085551023"));
	}

}
