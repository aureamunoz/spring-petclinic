package org.springframework.samples.petclinic.vet;

import java.util.Collection;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;

/**
 * Repository class for <code>Vet</code> domain objects.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 */
@ApplicationScoped
public class VetRepository implements PanacheRepositoryBase<Vet, Integer> {

	@CacheResult(cacheName = "vets")
	public Collection<Vet> findAllVets() {
		return listAll();
	}

	@CacheResult(cacheName = "vets")
	public List<Vet> findAllVetsPaginated(int page, int pageSize) {
		return findAll().page(Page.of(page - 1, pageSize)).list();
	}

	public long countAll() {
		return count();
	}

}