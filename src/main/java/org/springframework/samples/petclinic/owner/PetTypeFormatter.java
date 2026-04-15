package org.springframework.samples.petclinic.owner;

import java.util.Collection;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Helper to look up {@link PetType} by name from the database.
 */
@ApplicationScoped
public class PetTypeFormatter {

	private final PetTypeRepository types;

	@Inject
	public PetTypeFormatter(PetTypeRepository types) {
		this.types = types;
	}

	public String format(PetType petType) {
		String name = petType.getName();
		return name != null ? name : "<null>";
	}

	public PetType parse(String text) {
		Collection<PetType> petTypes = this.types.findPetTypes();
		for (PetType type : petTypes) {
			if (type.getName().equals(text)) {
				return type;
			}
		}
		throw new IllegalArgumentException("PetType not found: " + text);
	}

}