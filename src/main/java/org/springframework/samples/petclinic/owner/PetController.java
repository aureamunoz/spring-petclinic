package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.time.LocalDate;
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
	public Object processCreationForm(
			@RestPath int ownerId,
			@FormParam("name") String name,
			@FormParam("birthDate") String birthDateStr,
			@FormParam("type") String typeIdStr) {

		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		pet.setName(name);
		parseBirthDate(pet, birthDateStr);
		parseType(pet, typeIdStr);

		Map<String, String> errors = new PetValidator().validate(pet, owner, true);

		if (name != null && !name.isBlank() && pet.isNew() && owner.getPet(name, true) != null) {
			errors.put("name", "already exists");
		}

		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "must be a past date");
		}

		if (!errors.isEmpty()) {
			return petFormData(pet, owner, true, errors);
		}

		owner.addPet(pet);
		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId + "?message=New+Pet+has+been+Added")).build();
	}

	@GET
	@Path("/{petId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateForm(@RestPath int ownerId, @RestPath int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		return petFormData(pet, owner, false, Map.of());
	}

	@POST
	@Path("/{petId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateForm(
			@RestPath int ownerId,
			@RestPath int petId,
			@FormParam("name") String name,
			@FormParam("birthDate") String birthDateStr,
			@FormParam("type") String typeIdStr) {

		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		pet.setId(petId);
		pet.setName(name);
		parseBirthDate(pet, birthDateStr);
		parseType(pet, typeIdStr);

		Map<String, String> errors = new PetValidator().validate(pet, owner, false);

		if (name != null && !name.isBlank()) {
			Pet existingPet = owner.getPet(name, false);
			if (existingPet != null && !Objects.equals(existingPet.getId(), petId)) {
				errors.put("name", "already exists");
			}
		}

		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "must be a past date");
		}

		if (!errors.isEmpty()) {
			return petFormData(pet, owner, false, errors);
		}

		Pet existingPet = owner.getPet(petId);
		if (existingPet != null) {
			existingPet.setName(pet.getName());
			existingPet.setBirthDate(pet.getBirthDate());
			existingPet.setType(pet.getType());
		}
		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId + "?message=Pet+details+has+been+edited")).build();
	}

	private Owner findOwner(int ownerId) {
		return owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
	}

	private TemplateInstance petFormData(Pet pet, Owner owner, boolean isNew, Map<String, String> errors) {
		Integer selectedTypeId = pet.getType() != null ? pet.getType().getId() : null;
		return petForm.data("pet", pet)
			.data("owner", owner)
			.data("types", types.findPetTypes())
			.data("isNew", isNew)
			.data("errors", errors)
			.data("selectedTypeId", selectedTypeId)
			.data("menu", "owners");
	}

	private void parseBirthDate(Pet pet, String birthDateStr) {
		if (birthDateStr != null && !birthDateStr.isBlank()) {
			try {
				pet.setBirthDate(LocalDate.parse(birthDateStr));
			}
			catch (Exception e) {
				// leave null — validation will catch it
			}
		}
	}

	private void parseType(Pet pet, String typeIdStr) {
		if (typeIdStr != null && !typeIdStr.isBlank()) {
			try {
				int typeId = Integer.parseInt(typeIdStr);
				PetType type = types.findById(typeId);
				pet.setType(type);
			}
			catch (NumberFormatException e) {
				// leave null — validation will catch it
			}
		}
	}

}