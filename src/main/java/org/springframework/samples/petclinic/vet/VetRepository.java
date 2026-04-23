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
package org.springframework.samples.petclinic.vet;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Repository for {@link Vet} domain objects using Panache.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 */
@ApplicationScoped
public class VetRepository implements PanacheRepositoryBase<Vet, Integer> {

	/**
	 * Retrieve all {@link Vet}s from the data store, cached.
	 * @return a {@link List} of {@link Vet}s
	 */
	@Transactional
	@CacheResult(cacheName = "vets")
	public List<Vet> listAllCached() {
		return listAll();
	}

	/**
	 * Retrieve {@link Vet}s from data store in pages.
	 * @param page zero-based page index
	 * @param pageSize number of results per page
	 * @return a list of vets for the requested page
	 */
	@Transactional
	public List<Vet> findPaginated(int page, int pageSize) {
		return findAll().page(Page.of(page, pageSize)).list();
	}

}
