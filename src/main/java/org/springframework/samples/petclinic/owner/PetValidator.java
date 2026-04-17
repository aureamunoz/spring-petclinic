package org.springframework.samples.petclinic.owner;

import java.util.HashMap;
import java.util.Map;

public class PetValidator {

	private static final String REQUIRED = "required";

	public Map<String, String> validate(Pet pet, Owner owner, boolean isNew) {
		Map<String, String> errors = new HashMap<>();

		String name = pet.getName();
		if (name == null || name.isBlank()) {
			errors.put("name", REQUIRED);
		}

		if (isNew && pet.getType() == null) {
			errors.put("type", REQUIRED);
		}

		if (pet.getBirthDate() == null) {
			errors.put("birthDate", REQUIRED);
		}

		return errors;
	}

}