package org.springframework.samples.petclinic.owner;

import java.util.Collection;
import java.util.Objects;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class PetTypeFormatter {

	@Inject
	PetTypeRepository types;

	public String format(PetType petType) {
		String name = petType.getName();
		return name != null ? name : "<null>";
	}

	public PetType parse(String text) {
		Collection<PetType> findPetTypes = this.types.findPetTypes();
		for (PetType type : findPetTypes) {
			if (Objects.equals(type.getName(), text)) {
				return type;
			}
		}
		throw new IllegalArgumentException("type not found: " + text);
	}

}