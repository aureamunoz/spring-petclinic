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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

/**
 * Test class for the {@link PetController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@QuarkusTest
class PetControllerTests {

	// Owner 1 = George Franklin with pet 1 = Leo (cat) in H2 test data
	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	// Owner 5 = Peter McTavish — used for creation tests to avoid mutating owner 1
	// (which ClinicServiceTests checks for exactly 1 pet)
	private static final int CREATION_OWNER_ID = 5;

	@Test
	void initCreationForm() {
		given().when()
			.get("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
			.then()
			.statusCode(200);
	}

	@Test
	void processCreationFormSuccess() {
		given().redirects()
			.follow(false)
			.formParam("name", "Whiskers")
			.formParam("type", "cat")
			.formParam("birthDate", "2015-02-12")
			.when()
			.post("/owners/{ownerId}/pets/new", CREATION_OWNER_ID)
			.then()
			.statusCode(303);
	}

	@Nested
	class ProcessCreationFormHasErrors {

		@Test
		void processCreationFormWithBlankName() {
			given().formParam("name", "")
				.formParam("type", "cat")
				.formParam("birthDate", "2015-02-12")
				.when()
				.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
				.then()
				.statusCode(200)
				.body(containsString("required"));
		}

		@Test
		void processCreationFormWithDuplicateName() {
			// "Leo" already exists for owner 1
			given().formParam("name", "Leo")
				.formParam("type", "cat")
				.formParam("birthDate", "2015-02-12")
				.when()
				.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
				.then()
				.statusCode(200)
				.body(containsString("already exists"));
		}

		@Test
		void processCreationFormWithMissingPetType() {
			given().formParam("name", "Whiskers")
				.formParam("birthDate", "2015-02-12")
				.when()
				.post("/owners/{ownerId}/pets/new", TEST_OWNER_ID)
				.then()
				.statusCode(200)
				.body(containsString("required"));
		}

		@Test
		void initUpdateForm() {
			given().when()
				.get("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
				.then()
				.statusCode(200);
		}

	}

	@Test
	void processUpdateFormSuccess() {
		given().redirects()
			.follow(false)
			.formParam("name", "Leo")
			.formParam("type", "cat")
			.formParam("birthDate", "2010-09-07")
			.when()
			.post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
			.then()
			.statusCode(303);
	}

	@Nested
	class ProcessUpdateFormHasErrors {

		@Test
		void processUpdateFormWithBlankName() {
			given().formParam("name", "  ")
				.formParam("type", "cat")
				.formParam("birthDate", "2015-02-12")
				.when()
				.post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID)
				.then()
				.statusCode(200)
				.body(containsString("required"));
		}

	}

}
