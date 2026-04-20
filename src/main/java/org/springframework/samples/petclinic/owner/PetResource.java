package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.RestPath;

@Path("/owners/{ownerId:\\d+}")
@ApplicationScoped
public class PetResource {

	@Inject
	OwnerRepository owners;

	@Inject
	PetTypeRepository types;

	@Inject
	@Location("pets/createOrUpdatePetForm")
	Template petForm;

	@GET
	@Path("pets/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm(@RestPath int ownerId) {
		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		Collection<PetType> petTypes = this.types.findPetTypes();
		return petForm.data("pet", pet)
			.data("owner", owner)
			.data("types", petTypes)
			.data("active", "owners")
			.data("isNew", true)
			.data("errors", Map.of());
	}

	@POST
	@Path("pets/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	public Object processCreationForm(@RestPath int ownerId, @RestForm String name, @RestForm String birthDate,
			@RestForm String type) {
		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		pet.setName(name);
		setBirthDate(pet, birthDate);
		setPetType(pet, type);

		Map<String, String> errors = validatePet(pet, owner, true);
		if (!errors.isEmpty()) {
			Collection<PetType> petTypes = this.types.findPetTypes();
			return petForm.data("pet", pet)
				.data("owner", owner)
				.data("types", petTypes)
				.data("active", "owners")
				.data("isNew", true)
				.data("errors", errors);
		}

		owner.addPet(pet);
		this.owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	@GET
	@Path("pets/{petId:\\d+}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateForm(@RestPath int ownerId, @RestPath int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		Collection<PetType> petTypes = this.types.findPetTypes();
		return petForm.data("pet", pet)
			.data("owner", owner)
			.data("types", petTypes)
			.data("active", "owners")
			.data("isNew", false)
			.data("errors", Map.of());
	}

	@POST
	@Path("pets/{petId:\\d+}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	public Object processUpdateForm(@RestPath int ownerId, @RestPath int petId, @RestForm String name,
			@RestForm String birthDate, @RestForm String type) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);

		String petName = name;
		if (petName != null && !petName.isBlank()) {
			Pet existingPet = owner.getPet(petName, false);
			if (existingPet != null && !Objects.equals(existingPet.getId(), petId)) {
				Map<String, String> errors = Map.of("name", "already exists");
				Collection<PetType> petTypes = this.types.findPetTypes();
				return petForm.data("pet", pet)
					.data("owner", owner)
					.data("types", petTypes)
					.data("active", "owners")
					.data("isNew", false)
					.data("errors", errors);
			}
		}

		pet.setName(name);
		setBirthDate(pet, birthDate);
		setPetType(pet, type);

		Map<String, String> errors = validatePet(pet, owner, false);
		if (!errors.isEmpty()) {
			Collection<PetType> petTypes = this.types.findPetTypes();
			return petForm.data("pet", pet)
				.data("owner", owner)
				.data("types", petTypes)
				.data("active", "owners")
				.data("isNew", false)
				.data("errors", errors);
		}

		this.owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	private Owner findOwner(int ownerId) {
		return this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
	}

	private void setBirthDate(Pet pet, String birthDate) {
		if (birthDate != null && !birthDate.isBlank()) {
			try {
				pet.setBirthDate(LocalDate.parse(birthDate));
			}
			catch (Exception e) {
				// invalid date handled by validation
			}
		}
	}

	private void setPetType(Pet pet, String typeName) {
		if (typeName != null && !typeName.isBlank()) {
			for (PetType pt : this.types.findPetTypes()) {
				if (Objects.equals(pt.getName(), typeName)) {
					pet.setType(pt);
					return;
				}
			}
		}
	}

	private Map<String, String> validatePet(Pet pet, Owner owner, boolean isNew) {
		Map<String, String> errors = new HashMap<>();
		if (pet.getName() == null || pet.getName().isBlank()) {
			errors.put("name", "is required");
		}
		if (isNew && pet.getType() == null) {
			errors.put("type", "is required");
		}
		if (pet.getBirthDate() == null) {
			errors.put("birthDate", "is required");
		}
		else if (pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "invalid date");
		}
		if (pet.getName() != null && !pet.getName().isBlank() && isNew) {
			Pet existing = owner.getPet(pet.getName(), true);
			if (existing != null) {
				errors.put("name", "already exists");
			}
		}
		return errors;
	}

}
