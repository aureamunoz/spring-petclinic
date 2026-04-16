package org.springframework.samples.petclinic.vet;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

/**
 * Test class for the {@link VetController}
 */
@QuarkusTest
class VetControllerTests {

	@InjectMock
	VetRepository vets;

	private Vet james() {
		Vet james = new Vet();
		james.setFirstName("James");
		james.setLastName("Carter");
		james.setId(1);
		return james;
	}

	private Vet helen() {
		Vet helen = new Vet();
		helen.setFirstName("Helen");
		helen.setLastName("Leary");
		helen.setId(2);
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		helen.addSpecialty(radiology);
		return helen;
	}

	@BeforeEach
	void setup() {
		when(vets.findAllVets()).thenReturn(List.of(james(), helen()));
		when(vets.findAllVetsPaginated(anyInt(), anyInt())).thenReturn(List.of(james(), helen()));
		when(vets.countAll()).thenReturn(2L);
	}

	@Test
	void showVetListHtml() {
		given()
			.queryParam("page", 1)
			.when().get("/vets/list")
			.then()
			.statusCode(200)
			.body(containsString("Veterinarians"));
	}

	@Test
	void showResourcesVetList() {
		given()
			.accept("application/json")
			.when().get("/vets")
			.then()
			.statusCode(200)
			.body("vetList[0].id", is(1));
	}

}
