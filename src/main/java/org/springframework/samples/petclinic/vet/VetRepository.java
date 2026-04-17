package org.springframework.samples.petclinic.vet;

import java.util.Collection;
import java.util.List;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VetRepository implements PanacheRepositoryBase<Vet, Integer> {

	@CacheResult(cacheName = "vets")
	public Collection<Vet> findAllVets() {
		return listAll();
	}

	public List<Vet> findAllVets(int page, int size) {
		return findAll().page(Page.of(page, size)).list();
	}

	public long countAllVets() {
		return count();
	}

}