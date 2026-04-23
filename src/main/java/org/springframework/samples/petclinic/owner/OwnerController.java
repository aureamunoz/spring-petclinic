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
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Wick Dynex
 */
@Path("/")
@ApplicationScoped
public class OwnerController {

	@Inject
	OwnerRepository owners;

	@Inject
	Validator validator;

	@CheckedTemplate(requireTypeSafeExpressions = false)
	static class Templates {

		static native TemplateInstance createOrUpdateOwnerForm(Owner owner, Map<String, String> errors,
				String formAction, String submitText);

		static native TemplateInstance ownersList(List<Owner> listOwners, int currentPage, int totalPages,
				long totalItems);

		static native TemplateInstance ownerDetails(Owner owner);

		static native TemplateInstance findOwners(Owner owner, String error);

	}

	@GET
	@Path("/owners/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm() {
		return Templates.createOrUpdateOwnerForm(new Owner(), Map.of(), "/owners/new", "Add Owner");
	}

	@POST
	@Path("/owners/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processCreationForm(@FormParam("firstName") String firstName,
			@FormParam("lastName") String lastName, @FormParam("address") String address,
			@FormParam("city") String city, @FormParam("telephone") String telephone) {

		Owner owner = buildOwner(new Owner(), firstName, lastName, address, city, telephone);

		Map<String, String> errors = validate(owner);
		if (!errors.isEmpty()) {
			return Templates.createOrUpdateOwnerForm(owner, errors, "/owners/new", "Add Owner");
		}

		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
	}

	@GET
	@Path("/owners/find")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initFindForm() {
		return Templates.findOwners(new Owner(), null);
	}

	@GET
	@Path("/owners")
	@Produces(MediaType.TEXT_HTML)
	public Object processFindForm(@QueryParam("page") @DefaultValue("1") int page,
			@QueryParam("lastName") @DefaultValue("") String lastName) {

		int pageSize = 5;
		long total = owners.countByLastNameStartingWith(lastName);

		if (total == 0) {
			Owner owner = new Owner();
			owner.setLastName(lastName);
			return Templates.findOwners(owner, "not found");
		}

		if (total == 1) {
			List<Owner> found = owners.findByLastNameStartingWith(lastName, 0, 1);
			return Response.seeOther(URI.create("/owners/" + found.get(0).getId())).build();
		}

		List<Owner> list = owners.findByLastNameStartingWith(lastName, page - 1, pageSize);
		int totalPages = (int) Math.ceil((double) total / pageSize);
		return Templates.ownersList(list, page, totalPages, total);
	}

	@GET
	@Path("/owners/{ownerId}")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showOwner(@PathParam("ownerId") int ownerId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new NotFoundException("Owner not found with id: " + ownerId));
		return Templates.ownerDetails(owner);
	}

	@GET
	@Path("/owners/{ownerId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateOwnerForm(@PathParam("ownerId") int ownerId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new NotFoundException("Owner not found with id: " + ownerId));
		return Templates.createOrUpdateOwnerForm(owner, Map.of(), "/owners/" + ownerId + "/edit", "Update Owner");
	}

	@POST
	@Path("/owners/{ownerId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateOwnerForm(@PathParam("ownerId") int ownerId,
			@FormParam("firstName") String firstName, @FormParam("lastName") String lastName,
			@FormParam("address") String address, @FormParam("city") String city,
			@FormParam("telephone") String telephone) {

		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new NotFoundException("Owner not found with id: " + ownerId));

		Owner candidate = buildOwner(new Owner(), firstName, lastName, address, city, telephone);
		Map<String, String> errors = validate(candidate);
		if (!errors.isEmpty()) {
			return Templates.createOrUpdateOwnerForm(candidate, errors, "/owners/" + ownerId + "/edit", "Update Owner");
		}

		buildOwner(owner, firstName, lastName, address, city, telephone);
		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	private Owner buildOwner(Owner owner, String firstName, String lastName, String address, String city,
			String telephone) {
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);
		return owner;
	}

	private Map<String, String> validate(Owner owner) {
		Map<String, String> errors = new LinkedHashMap<>();
		Set<ConstraintViolation<Owner>> violations = validator.validate(owner);
		for (ConstraintViolation<Owner> v : violations) {
			errors.put(v.getPropertyPath().toString(), v.getMessage());
		}
		return errors;
	}

}
