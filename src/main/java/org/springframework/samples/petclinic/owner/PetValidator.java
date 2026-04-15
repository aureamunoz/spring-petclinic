package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Validator for {@link Pet} forms.
 */
public class PetValidator {

	private static final String REQUIRED = "required";

	public Map<String, String> validate(Pet pet, Owner owner, boolean isNew) {
		Map<String, String> errors = new LinkedHashMap<>();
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
		else if (pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "Birth date cannot be in the future");
		}

		if (name != null && !name.isBlank() && isNew && owner.getPet(name, true) != null) {
			errors.put("name", "already exists");
		}

		return errors;
	}

}
