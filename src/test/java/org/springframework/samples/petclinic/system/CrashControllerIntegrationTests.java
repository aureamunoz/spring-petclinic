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

package org.springframework.samples.petclinic.system;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

/**
 * Integration Test for {@link CrashController}.
 *
 * @author Alex Lutz
 */
@QuarkusTest
class CrashControllerIntegrationTests {

	@Test
	void triggerExceptionHtml() {
		given().header("Accept", "text/html")
			.when()
			.get("/oups")
			.then()
			.statusCode(500)
			.body(containsString("Something happened"));
	}

	@Test
	void triggerException() {
		given().when()
			.get("/oups")
			.then()
			.statusCode(500);
	}

}
