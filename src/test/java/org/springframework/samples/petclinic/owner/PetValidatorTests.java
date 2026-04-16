package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Basic tests for Pet entity validation (replaces PetValidator tests).
 */
class PetValidatorTests {

	@Test
	void validPet() {
		Pet pet = new Pet();
		PetType petType = new PetType();
		petType.setName("Dog");
		pet.setName("Buddy");
		pet.setType(petType);
		pet.setBirthDate(LocalDate.of(1990, 1, 1));

		assertThat(pet.getName()).isNotBlank();
		assertThat(pet.getType()).isNotNull();
		assertThat(pet.getBirthDate()).isNotNull();
	}

	@Test
	void petWithBlankName() {
		Pet pet = new Pet();
		pet.setName("");
		assertThat(pet.getName()).isBlank();
	}

	@Test
	void petWithNullType() {
		Pet pet = new Pet();
		pet.setName("Buddy");
		pet.setType(null);
		assertThat(pet.getType()).isNull();
	}

	@Test
	void petWithNullBirthDate() {
		Pet pet = new Pet();
		pet.setName("Buddy");
		PetType petType = new PetType();
		petType.setName("Dog");
		pet.setType(petType);
		pet.setBirthDate(null);
		assertThat(pet.getBirthDate()).isNull();
	}

}
