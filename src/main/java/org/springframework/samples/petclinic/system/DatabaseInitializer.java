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

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.sql.DataSource;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Runs SQL init scripts on startup, replicating Spring Boot's spring.sql.init behavior.
 * Scripts are idempotent so they can safely run on each startup.
 */
@ApplicationScoped
public class DatabaseInitializer {

	@ConfigProperty(name = "database", defaultValue = "h2")
	String database;

	@Inject
	DataSource dataSource;

	void onStart(@Observes StartupEvent event) {
		executeSqlScript("db/" + database + "/schema.sql");
		executeSqlScript("db/" + database + "/data.sql");
	}

	private void executeSqlScript(String resourcePath) {
		try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
			if (is == null) {
				return;
			}
			String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
			try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
				for (String statement : sql.split(";")) {
					String trimmed = statement.strip();
					if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
						stmt.execute(trimmed);
					}
				}
			}
		}
		catch (Exception e) {
			throw new RuntimeException("Failed to execute SQL script: " + resourcePath, e);
		}
	}

}
