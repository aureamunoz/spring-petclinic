package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.jboss.resteasy.reactive.RestPath;

@Path("/owners/{ownerId}/pets")
@ApplicationScoped
public class PetController {

	@Inject
	OwnerRepository owners;

	@Inject
	PetTypeRepository types;

	@Inject
	@Location("pets/createOrUpdatePetForm")
	Template petForm;

	private final PetValidator petValidator = new PetValidator();

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm(@RestPath int ownerId) {
		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		return petFormData(pet, owner, true, Map.of());
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processCreationForm(@RestPath int ownerId, @FormParam("name") String name,
			@FormParam("birthDate") String birthDateStr, @FormParam("type") String typeIdStr) {

		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		populatePet(pet, name, birthDateStr, typeIdStr);

		Map<String, String> errors = petValidator.validate(pet, owner, true);
		if (!errors.isEmpty()) {
			return petFormData(pet, owner, true, errors);
		}

		owner.addPet(pet);
		owners.save(owner);
		String message = URLEncoder.encode("New Pet has been Added", StandardCharsets.UTF_8);
		return Response.seeOther(URI.create("/owners/" + ownerId + "?message=" + message)).build();
	}

	@GET
	@Path("/{petId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateForm(@RestPath int ownerId, @RestPath int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet not found with id: " + petId);
		}
		return petFormData(pet, owner, false, Map.of());
	}

	@POST
	@Path("/{petId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateForm(@RestPath int ownerId, @RestPath int petId,
			@FormParam("name") String name, @FormParam("birthDate") String birthDateStr,
			@FormParam("type") String typeIdStr) {

		Owner owner = findOwner(ownerId);
		Pet existingPet = owner.getPet(petId);
		if (existingPet == null) {
			throw new IllegalArgumentException("Pet not found with id: " + petId);
		}

		Pet pet = new Pet();
		pet.setId(petId);
		populatePet(pet, name, birthDateStr, typeIdStr);

		// Check for duplicate names (excluding the current pet)
		Map<String, String> errors = petValidator.validate(pet, owner, false);
		if (name != null && !name.isBlank()) {
			Pet duplicate = owner.getPet(name, false);
			if (duplicate != null && !Objects.equals(duplicate.getId(), petId)) {
				errors.put("name", "already exists");
			}
		}

		if (!errors.isEmpty()) {
			return petFormData(pet, owner, false, errors);
		}

		existingPet.setName(pet.getName());
		existingPet.setBirthDate(pet.getBirthDate());
		existingPet.setType(pet.getType());

		owners.save(owner);
		String message = URLEncoder.encode("Pet details has been edited", StandardCharsets.UTF_8);
		return Response.seeOther(URI.create("/owners/" + ownerId + "?message=" + message)).build();
	}

	private TemplateInstance petFormData(Pet pet, Owner owner, boolean isNew, Map<String, String> errors) {
		Integer selectedTypeId = pet.getType() != null ? pet.getType().getId() : null;
		return petForm.data("pet", pet)
			.data("owner", owner)
			.data("types", types.findPetTypes())
			.data("isNew", isNew)
			.data("errors", errors)
			.data("selectedTypeId", selectedTypeId);
	}

	private Owner findOwner(int ownerId) {
		return owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
	}

	private void populatePet(Pet pet, String name, String birthDateStr, String typeIdStr) {
		pet.setName(name);

		if (birthDateStr != null && !birthDateStr.isEmpty()) {
			try {
				pet.setBirthDate(LocalDate.parse(birthDateStr));
			}
			catch (DateTimeParseException e) {
				// leave null, validator will catch it
			}
		}

		if (typeIdStr != null && !typeIdStr.isEmpty()) {
			try {
				PetType type = types.findById(Integer.parseInt(typeIdStr));
				pet.setType(type);
			}
			catch (NumberFormatException e) {
				// leave null, validator will catch it
			}
		}
	}

}
