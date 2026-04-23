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
import java.util.Map;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Dave Syer
 * @author Wick Dynex
 */
@ApplicationScoped
@Path("/")
public class VisitController {

	@Inject
	OwnerRepository owners;

	@CheckedTemplate(requireTypeSafeExpressions = false)
	static class Templates {

		static native TemplateInstance createOrUpdateVisitForm(Owner owner, Pet pet, Visit visit,
				Map<String, String> errors);

	}

	@GET
	@Path("/owners/{ownerId}/pets/{petId}/visits/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initNewVisitForm(@PathParam("ownerId") int ownerId,
			@PathParam("petId") int petId) {
		Owner owner = loadOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null)
			throw new NotFoundException("Pet not found with id: " + petId);
		return Templates.createOrUpdateVisitForm(owner, pet, new Visit(), Map.of());
	}

	@POST
	@Path("/owners/{ownerId}/pets/{petId}/visits/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processNewVisitForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId,
			@FormParam("date") String dateStr, @FormParam("description") String description) {

		Owner owner = loadOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null)
			throw new NotFoundException("Pet not found with id: " + petId);

		Visit visit = new Visit();
		visit.setDate(parseDateOrToday(dateStr));
		visit.setDescription(description);

		Map<String, String> errors = new LinkedHashMap<>();
		if (description == null || description.isBlank()) {
			errors.put("description", "required");
		}

		if (!errors.isEmpty()) {
			return Templates.createOrUpdateVisitForm(owner, pet, visit, errors);
		}

		owner.addVisit(petId, visit);
		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	private Owner loadOwner(int ownerId) {
		return owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new NotFoundException("Owner not found with id: " + ownerId));
	}

	private LocalDate parseDateOrToday(String dateStr) {
		if (dateStr == null || dateStr.isBlank())
			return LocalDate.now();
		try {
			return LocalDate.parse(dateStr);
		}
		catch (DateTimeParseException e) {
			return LocalDate.now();
		}
	}

}
