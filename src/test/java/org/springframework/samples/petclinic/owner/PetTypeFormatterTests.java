package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PetTypeFormatterTests {

	@Mock
	private PetTypeRepository types;

	private PetTypeFormatter petTypeFormatter;

	@BeforeEach
	void setup() {
		this.petTypeFormatter = new PetTypeFormatter();
		this.petTypeFormatter.types = types;
	}

	@Test
	void testFormat() {
		PetType petType = new PetType();
		petType.setName("Hamster");
		String petTypeName = this.petTypeFormatter.format(petType);
		assertThat(petTypeName).isEqualTo("Hamster");
	}

	@Test
	void shouldParse() {
		given(types.findPetTypes()).willReturn(makePetTypes());
		PetType petType = petTypeFormatter.parse("Bird");
		assertThat(petType.getName()).isEqualTo("Bird");
	}

	@Test
	void shouldThrowIllegalArgumentException() {
		given(types.findPetTypes()).willReturn(makePetTypes());
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			petTypeFormatter.parse("Fish");
		});
	}

	private List<PetType> makePetTypes() {
		List<PetType> petTypes = new ArrayList<>();
		petTypes.add(new PetType() {
			{
				setName("Dog");
			}
		});
		petTypes.add(new PetType() {
			{
				setName("Bird");
			}
		});
		return petTypes;
	}

}