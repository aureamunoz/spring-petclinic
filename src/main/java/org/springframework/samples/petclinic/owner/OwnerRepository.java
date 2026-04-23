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

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Repository for {@link Owner} domain objects using Panache.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Wick Dynex
 */
@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

	/**
	 * Retrieve {@link Owner}s from the data store by last name, returning all owners
	 * whose last name <i>starts</i> with the given name.
	 * @param lastName Value to search for
	 * @param page zero-based page index
	 * @param pageSize number of results per page
	 * @return a list of matching {@link Owner}s (or an empty list if none found)
	 */
	public List<Owner> findByLastNameStartingWith(String lastName, int page, int pageSize) {
		return find("lastName like ?1", lastName + "%").page(Page.of(page, pageSize)).list();
	}

	/**
	 * Count all owners whose last name starts with the given value.
	 * @param lastName Value to search for
	 * @return the total count of matching owners
	 */
	public long countByLastNameStartingWith(String lastName) {
		return count("lastName like ?1", lastName + "%");
	}

	// findByIdOptional(Integer) is inherited from PanacheRepositoryBase

}
