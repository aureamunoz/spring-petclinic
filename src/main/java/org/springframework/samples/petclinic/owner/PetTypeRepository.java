package org.springframework.samples.petclinic.owner;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;

/**
 * Repository class for <code>PetType</code> domain objects.
 *
 * @author Patrick Baumgartner
 */
@ApplicationScoped
public class PetTypeRepository implements PanacheRepositoryBase<PetType, Integer> {

	public List<PetType> findPetTypes() {
		return find("ORDER BY name").list();
	}

}