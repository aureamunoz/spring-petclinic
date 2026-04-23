/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Wick Dynex
 */
@ApplicationScoped
@Path("/")
public class PetController {

	@Inject
	OwnerRepository owners;

	@Inject
	PetTypeRepository petTypes;

	@CheckedTemplate(requireTypeSafeExpressions = false)
	static class Templates {

		static native TemplateInstance createOrUpdatePetForm(Owner owner, Pet pet, List<PetType> types,
				Map<String, String> errors, String formAction, String submitText);

	}

	@GET
	@Path("/owners/{ownerId}/pets/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm(@PathParam("ownerId") int ownerId) {
		Owner owner = loadOwner(ownerId);
		return Templates.createOrUpdatePetForm(owner, new Pet(), petTypes.findPetTypes(), Map.of(),
				"/owners/" + ownerId + "/pets/new", "Add Pet");
	}

	@POST
	@Path("/owners/{ownerId}/pets/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processCreationForm(@PathParam("ownerId") int ownerId, @FormParam("name") String name,
			@FormParam("birthDate") String birthDateStr, @FormParam("type") String typeName) {

		Owner owner = loadOwner(ownerId);
		Pet pet = new Pet();
		pet.setName(name);
		pet.setBirthDate(parseBirthDate(birthDateStr));
		pet.setType(findPetType(typeName));

		Map<String, String> errors = validatePet(pet, true);

		if (name != null && !name.isBlank() && owner.getPet(name, true) != null) {
			errors.put("name", "already exists");
		}
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "invalid date");
		}

		if (!errors.isEmpty()) {
			return Templates.createOrUpdatePetForm(owner, pet, petTypes.findPetTypes(), errors,
					"/owners/" + ownerId + "/pets/new", "Add Pet");
		}

		owner.addPet(pet);
		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	@GET
	@Path("/owners/{ownerId}/pets/{petId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
		Owner owner = loadOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null)
			throw new NotFoundException("Pet not found with id: " + petId);
		return Templates.createOrUpdatePetForm(owner, pet, petTypes.findPetTypes(), Map.of(),
				"/owners/" + ownerId + "/pets/" + petId + "/edit", "Update Pet");
	}

	@POST
	@Path("/owners/{ownerId}/pets/{petId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId,
			@FormParam("name") String name, @FormParam("birthDate") String birthDateStr,
			@FormParam("type") String typeName) {

		Owner owner = loadOwner(ownerId);
		Pet existingPet = owner.getPet(petId);
		if (existingPet == null)
			throw new NotFoundException("Pet not found with id: " + petId);

		Pet candidate = new Pet();
		candidate.setName(name);
		candidate.setBirthDate(parseBirthDate(birthDateStr));
		candidate.setType(findPetType(typeName));

		Map<String, String> errors = validatePet(candidate, false);

		if (name != null && !name.isBlank()) {
			Pet duplicate = owner.getPet(name, false);
			if (duplicate != null && !Objects.equals(duplicate.getId(), existingPet.getId())) {
				errors.put("name", "already exists");
			}
		}
		if (candidate.getBirthDate() != null && candidate.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "invalid date");
		}

		if (!errors.isEmpty()) {
			return Templates.createOrUpdatePetForm(owner, candidate, petTypes.findPetTypes(), errors,
					"/owners/" + ownerId + "/pets/" + petId + "/edit", "Update Pet");
		}

		existingPet.setName(name);
		existingPet.setBirthDate(parseBirthDate(birthDateStr));
		existingPet.setType(findPetType(typeName));
		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	private Owner loadOwner(int ownerId) {
		return owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new NotFoundException("Owner not found with id: " + ownerId));
	}

	private LocalDate parseBirthDate(String dateStr) {
		if (dateStr == null || dateStr.isBlank())
			return null;
		try {
			return LocalDate.parse(dateStr);
		}
		catch (DateTimeParseException e) {
			return null;
		}
	}

	private PetType findPetType(String name) {
		if (name == null || name.isBlank())
			return null;
		return petTypes.findPetTypes().stream().filter(t -> t.getName().equals(name)).findFirst().orElse(null);
	}

	private Map<String, String> validatePet(Pet pet, boolean isNew) {
		Map<String, String> errors = new LinkedHashMap<>();
		if (pet.getName() == null || pet.getName().isBlank()) {
			errors.put("name", "required");
		}
		if (isNew && pet.getType() == null) {
			errors.put("type", "required");
		}
		if (pet.getBirthDate() == null) {
			errors.put("birthDate", "required");
		}
		return errors;
	}

}
