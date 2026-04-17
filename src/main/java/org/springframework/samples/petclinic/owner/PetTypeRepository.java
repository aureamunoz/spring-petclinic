package org.springframework.samples.petclinic.owner;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PetTypeRepository implements PanacheRepositoryBase<PetType, Integer> {

	public List<PetType> findPetTypes() {
		return listAll(Sort.by("name"));
	}

}