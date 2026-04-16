package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Wick Dynex
 */
@Path("/owners/{ownerId}/pets")
@ApplicationScoped
public class PetController {

	private final OwnerRepository owners;

	private final PetTypeRepository types;

	@Location("pets/createOrUpdatePetForm")
	Template createOrUpdatePetForm;

	public PetController(OwnerRepository owners, PetTypeRepository types) {
		this.owners = owners;
		this.types = types;
	}

	private Owner findOwner(int ownerId) {
		return owners.findOwnerById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException(
					"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
	}

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm(@PathParam("ownerId") int ownerId) {
		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		Collection<PetType> petTypes = types.findPetTypes();
		return createOrUpdatePetForm.data("owner", owner)
			.data("pet", pet)
			.data("types", petTypes)
			.data("errors", new HashMap<String, String>())
			.data("activeMenu", "owners");
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processCreationForm(@PathParam("ownerId") int ownerId,
			@FormParam("name") String name,
			@FormParam("birthDate") String birthDateStr,
			@FormParam("type") String typeName) {
		Owner owner = findOwner(ownerId);
		Collection<PetType> petTypes = types.findPetTypes();
		Map<String, String> errors = new HashMap<>();

		Pet pet = new Pet();
		pet.setName(name);

		// Parse birth date
		LocalDate birthDate = null;
		if (birthDateStr != null && !birthDateStr.isBlank()) {
			try {
				birthDate = LocalDate.parse(birthDateStr);
				pet.setBirthDate(birthDate);
				if (birthDate.isAfter(LocalDate.now())) {
					errors.put("birthDate", "Birth date cannot be in the future");
				}
			}
			catch (Exception e) {
				errors.put("birthDate", "Invalid date format");
			}
		}
		else {
			errors.put("birthDate", "required");
		}

		// Parse type
		if (typeName != null && !typeName.isBlank()) {
			PetType foundType = petTypes.stream()
				.filter(t -> t.getName().equals(typeName) || String.valueOf(t.getId()).equals(typeName))
				.findFirst()
				.orElse(null);
			if (foundType != null) {
				pet.setType(foundType);
			}
			else {
				errors.put("type", "Invalid pet type");
			}
		}
		else {
			errors.put("type", "required");
		}

		// Validate name
		if (name == null || name.isBlank()) {
			errors.put("name", "required");
		}
		else if (owner.getPet(name, true) != null) {
			errors.put("name", "already exists");
		}

		if (!errors.isEmpty()) {
			return createOrUpdatePetForm.data("owner", owner)
				.data("pet", pet)
				.data("types", petTypes)
				.data("errors", errors)
				.data("activeMenu", "owners");
		}

		owner.addPet(pet);
		owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	@GET
	@Path("/{petId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateForm(@PathParam("ownerId") int ownerId,
			@PathParam("petId") int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		Collection<PetType> petTypes = types.findPetTypes();
		return createOrUpdatePetForm.data("owner", owner)
			.data("pet", pet)
			.data("types", petTypes)
			.data("errors", new HashMap<String, String>())
			.data("activeMenu", "owners");
	}

	@POST
	@Path("/{petId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateForm(@PathParam("ownerId") int ownerId,
			@PathParam("petId") int petId,
			@FormParam("name") String name,
			@FormParam("birthDate") String birthDateStr,
			@FormParam("type") String typeName) {
		Owner owner = findOwner(ownerId);
		Collection<PetType> petTypes = types.findPetTypes();
		Map<String, String> errors = new HashMap<>();

		Pet pet = owner.getPet(petId);

		// Parse birth date
		LocalDate birthDate = null;
		if (birthDateStr != null && !birthDateStr.isBlank()) {
			try {
				birthDate = LocalDate.parse(birthDateStr);
				if (birthDate.isAfter(LocalDate.now())) {
					errors.put("birthDate", "Birth date cannot be in the future");
				}
			}
			catch (Exception e) {
				errors.put("birthDate", "Invalid date format");
			}
		}
		else {
			errors.put("birthDate", "required");
		}

		// Parse type
		PetType foundType = null;
		if (typeName != null && !typeName.isBlank()) {
			foundType = petTypes.stream()
				.filter(t -> t.getName().equals(typeName) || String.valueOf(t.getId()).equals(typeName))
				.findFirst()
				.orElse(null);
			if (foundType == null) {
				errors.put("type", "Invalid pet type");
			}
		}
		else {
			errors.put("type", "required");
		}

		// Validate name
		if (name == null || name.isBlank()) {
			errors.put("name", "required");
		}
		else {
			Pet existingPet = owner.getPet(name, false);
			if (existingPet != null && !java.util.Objects.equals(existingPet.getId(), petId)) {
				errors.put("name", "already exists");
			}
		}

		if (!errors.isEmpty()) {
			return createOrUpdatePetForm.data("owner", owner)
				.data("pet", pet)
				.data("types", petTypes)
				.data("errors", errors)
				.data("activeMenu", "owners");
		}

		// Update existing pet's properties
		pet.setName(name);
		pet.setBirthDate(birthDate);
		pet.setType(foundType);
		owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

}