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
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Repository for {@link PetType} domain objects using Panache.
 *
 * @author Patrick Baumgartner
 */
@ApplicationScoped
public class PetTypeRepository implements PanacheRepositoryBase<PetType, Integer> {

	/**
	 * Retrieve all {@link PetType}s from the data store ordered by name.
	 * @return a list of {@link PetType}s
	 */
	public List<PetType> findPetTypes() {
		return listAll(Sort.ascending("name"));
	}

}
