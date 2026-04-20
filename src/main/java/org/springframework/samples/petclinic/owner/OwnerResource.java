package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.RestPath;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Path("/owners")
@ApplicationScoped
public class OwnerResource {

	@Inject
	OwnerRepository owners;

	@Inject
	Validator validator;

	@Inject
	@Location("owners/createOrUpdateOwnerForm")
	Template ownerForm;

	@Inject
	@Location("owners/findOwners")
	Template findOwnersTemplate;

	@Inject
	@Location("owners/ownersList")
	Template ownersListTemplate;

	@Inject
	@Location("owners/ownerDetails")
	Template ownerDetailsTemplate;

	@GET
	@Path("new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm() {
		return ownerForm.data("owner", new Owner())
			.data("active", "owners")
			.data("isNew", true)
			.data("errors", Map.of());
	}

	@POST
	@Path("new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	public Object processCreationForm(@RestForm String firstName, @RestForm String lastName,
			@RestForm String address, @RestForm String city, @RestForm String telephone) {
		Owner owner = new Owner();
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);

		Map<String, String> errors = validateOwner(owner);
		if (!errors.isEmpty()) {
			return ownerForm.data("owner", owner).data("active", "owners").data("isNew", true).data("errors", errors);
		}

		this.owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
	}

	@GET
	@Path("find")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initFindForm() {
		return findOwnersTemplate.data("active", "owners").data("notFound", false).data("lastName", "");
	}

	@GET
	@Produces(MediaType.TEXT_HTML)
	public Object processFindForm(@QueryParam("page") @DefaultValue("1") int page,
			@QueryParam("lastName") @DefaultValue("") String lastName) {
		Page<Owner> ownersResults = findPaginatedForOwnersLastName(page, lastName);
		if (ownersResults.isEmpty()) {
			return findOwnersTemplate.data("active", "owners").data("notFound", true).data("lastName", lastName);
		}

		if (ownersResults.getTotalElements() == 1) {
			Owner owner = ownersResults.iterator().next();
			return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
		}

		List<Owner> listOwners = ownersResults.getContent();
		return ownersListTemplate.data("active", "owners")
			.data("listOwners", listOwners)
			.data("currentPage", page)
			.data("totalPages", ownersResults.getTotalPages())
			.data("totalItems", ownersResults.getTotalElements());
	}

	@GET
	@Path("{ownerId:\\d+}")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showOwner(@RestPath int ownerId) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		return ownerDetailsTemplate.data("owner", owner).data("active", "owners");
	}

	@GET
	@Path("{ownerId:\\d+}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateOwnerForm(@RestPath int ownerId) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		return ownerForm.data("owner", owner).data("active", "owners").data("isNew", false).data("errors", Map.of());
	}

	@POST
	@Path("{ownerId:\\d+}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	public Object processUpdateOwnerForm(@RestPath int ownerId, @RestForm String firstName,
			@RestForm String lastName, @RestForm String address, @RestForm String city,
			@RestForm String telephone) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);

		Map<String, String> errors = validateOwner(owner);
		if (!errors.isEmpty()) {
			return ownerForm.data("owner", owner)
				.data("active", "owners")
				.data("isNew", false)
				.data("errors", errors);
		}

		this.owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	private Page<Owner> findPaginatedForOwnersLastName(int page, String lastname) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		return owners.findByLastNameStartingWith(lastname, pageable);
	}

	private Map<String, String> validateOwner(Owner owner) {
		Set<ConstraintViolation<Owner>> violations = validator.validate(owner);
		Map<String, String> errors = new HashMap<>();
		for (ConstraintViolation<Owner> v : violations) {
			errors.put(v.getPropertyPath().toString(), v.getMessage());
		}
		return errors;
	}

}
