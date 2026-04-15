package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link PetValidator}
 *
 * @author Wick Dynex
 */
class PetValidatorTests {

	private PetValidator petValidator;

	private Pet pet;

	private PetType petType;

	private Owner owner;

	private static final String petName = "Buddy";

	private static final String petTypeName = "Dog";

	private static final LocalDate petBirthDate = LocalDate.of(1990, 1, 1);

	@BeforeEach
	void setUp() {
		petValidator = new PetValidator();
		pet = new Pet();
		petType = new PetType();
		owner = new Owner();
		owner.setFirstName("Test");
		owner.setLastName("Owner");
		owner.setAddress("123 Street");
		owner.setCity("City");
		owner.setTelephone("1234567890");
	}

	@Test
	void validate() {
		petType.setName(petTypeName);
		pet.setName(petName);
		pet.setType(petType);
		pet.setBirthDate(petBirthDate);

		Map<String, String> errors = petValidator.validate(pet, owner, true);

		assertThat(errors).isEmpty();
	}

	@Nested
	class ValidateHasErrors {

		@Test
		void validateWithInvalidPetName() {
			petType.setName(petTypeName);
			pet.setName("");
			pet.setType(petType);
			pet.setBirthDate(petBirthDate);

			Map<String, String> errors = petValidator.validate(pet, owner, true);

			assertThat(errors).containsKey("name");
		}

		@Test
		void validateWithInvalidPetType() {
			pet.setName(petName);
			pet.setType(null);
			pet.setBirthDate(petBirthDate);

			Map<String, String> errors = petValidator.validate(pet, owner, true);

			assertThat(errors).containsKey("type");
		}

		@Test
		void validateWithInvalidBirthDate() {
			petType.setName(petTypeName);
			pet.setName(petName);
			pet.setType(petType);
			pet.setBirthDate(null);

			Map<String, String> errors = petValidator.validate(pet, owner, true);

			assertThat(errors).containsKey("birthDate");
		}

	}

}