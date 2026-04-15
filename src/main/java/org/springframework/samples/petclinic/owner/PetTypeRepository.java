package org.springframework.samples.petclinic.owner;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PetTypeRepository implements PanacheRepositoryBase<PetType, Integer> {

	public List<PetType> findPetTypes() {
		return list("ORDER BY name");
	}

}