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
		List<Vet> vetList = List.of(james(), helen());
		org.mockito.BDDMockito.given(this.vets.findAllVets(anyInt(), anyInt())).willReturn(vetList);
		org.mockito.BDDMockito.given(this.vets.countAllVets()).willReturn(2L);
		org.mockito.BDDMockito.given(this.vets.findAllVets()).willReturn(vetList);
	}

	@Test
	void showVetListHtml() {
		given()
			.when().get("/vets/list?page=1")
			.then()
			.statusCode(200)
			.body(containsString("James"))
			.body(containsString("Carter"));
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
