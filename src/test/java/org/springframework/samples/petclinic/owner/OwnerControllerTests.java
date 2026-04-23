/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

/**
 * Test class for {@link OwnerController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@QuarkusTest
class OwnerControllerTests {

	// Owner 1 = George Franklin in H2 test data
	private static final int TEST_OWNER_ID = 1;

	// Owner 2 = Betty Davis (used for update tests to avoid interfering with Franklin
	// search)
	private static final int UPDATE_OWNER_ID = 2;

	@Test
	void initCreationForm() {
		given().when().get("/owners/new").then().statusCode(200);
	}

	@Test
	void processCreationFormSuccess() {
		given().redirects()
			.follow(false)
			.formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "123 Caramel Street")
			.formParam("city", "London")
			.formParam("telephone", "1316761638")
			.when()
			.post("/owners/new")
			.then()
			.statusCode(303);
	}

	@Test
	void processCreationFormHasErrors() {
		given().formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("city", "London")
			.when()
			.post("/owners/new")
			.then()
			.statusCode(200)
			.body(containsString("has-error"));
	}

	@Test
	void initFindForm() {
		given().when().get("/owners/find").then().statusCode(200);
	}

	@Test
	void processFindFormSuccess() {
		given().when().get("/owners?page=1").then().statusCode(200);
	}

	@Test
	void processFindFormByLastName() {
		given().redirects()
			.follow(false)
			.when()
			.get("/owners?page=1&lastName=Franklin")
			.then()
			.statusCode(303)
			.header("Location", containsString("/owners/"));
	}

	@Test
	void processFindFormNoOwnersFound() {
		given().when()
			.get("/owners?page=1&lastName=XxUnknownXx")
			.then()
			.statusCode(200)
			.body(containsString("not found"));
	}

	@Test
	void initUpdateOwnerForm() {
		given().when().get("/owners/{ownerId}/edit", TEST_OWNER_ID).then().statusCode(200);
	}

	@Test
	void processUpdateOwnerFormSuccess() {
		given().redirects()
			.follow(false)
			.formParam("firstName", "Betty")
			.formParam("lastName", "Davis")
			.formParam("address", "638 Cardinal Ave.")
			.formParam("city", "Sun Prairie")
			.formParam("telephone", "6085551749")
			.when()
			.post("/owners/{ownerId}/edit", UPDATE_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Test
	void processUpdateOwnerFormHasErrors() {
		given().formParam("firstName", "Joe")
			.formParam("lastName", "Bloggs")
			.formParam("address", "")
			.formParam("telephone", "")
			.when()
			.post("/owners/{ownerId}/edit", TEST_OWNER_ID)
			.then()
			.statusCode(200)
			.body(containsString("has-error"));
	}

	@Test
	void showOwner() {
		given().when().get("/owners/{ownerId}", TEST_OWNER_ID).then().statusCode(200);
	}

}
