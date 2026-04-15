package org.springframework.samples.petclinic.vet;

import java.util.List;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VetRepository implements PanacheRepositoryBase<Vet, Integer> {

	@CacheResult(cacheName = "vets")
	public List<Vet> findAllVets() {
		return listAll();
	}

	public List<Vet> findAllVets(int pageIndex, int pageSize) {
		return findAll().page(pageIndex, pageSize).list();
	}

	public long countAllVets() {
		return count();
	}

}