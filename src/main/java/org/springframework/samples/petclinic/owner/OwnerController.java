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
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.jboss.resteasy.reactive.RestPath;

@Path("/owners")
@ApplicationScoped
public class OwnerController {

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
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm() {
		return ownerForm.data("owner", new Owner())
			.data("isNew", true)
			.data("errors", Map.of())
			.data("menu", "owners");
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processCreationForm(
			@FormParam("firstName") String firstName,
			@FormParam("lastName") String lastName,
			@FormParam("address") String address,
			@FormParam("city") String city,
			@FormParam("telephone") String telephone) {

		Owner owner = new Owner();
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);

		Map<String, String> errors = validateOwner(owner);
		if (!errors.isEmpty()) {
			return ownerForm.data("owner", owner)
				.data("isNew", true)
				.data("errors", errors)
				.data("menu", "owners");
		}

		owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
	}

	@GET
	@Path("/find")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initFindForm() {
		return findOwnersTemplate.data("owner", new Owner())
			.data("notFound", false)
			.data("menu", "owners");
	}

	@GET
	@Produces(MediaType.TEXT_HTML)
	public Object processFindForm(
			@QueryParam("page") @DefaultValue("1") int page,
			@QueryParam("lastName") @DefaultValue("") String lastName) {

		int pageSize = 5;
		List<Owner> ownerResults = owners.findByLastNameStartingWith(lastName, page - 1, pageSize);
		long totalElements = owners.countByLastNameStartingWith(lastName);

		if (totalElements == 0) {
			return findOwnersTemplate.data("owner", new Owner())
				.data("notFound", true)
				.data("menu", "owners");
		}

		if (totalElements == 1) {
			Owner owner = ownerResults.get(0);
			return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
		}

		int totalPages = (int) Math.ceil((double) totalElements / pageSize);
		return ownersListTemplate.data("listOwners", ownerResults)
			.data("currentPage", page)
			.data("totalPages", totalPages)
			.data("totalItems", totalElements)
			.data("menu", "owners");
	}

	@GET
	@Path("/{ownerId}")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showOwner(@RestPath int ownerId,
			@QueryParam("message") String message,
			@QueryParam("error") String error) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));

		return ownerDetailsTemplate.data("owner", owner)
			.data("message", message)
			.data("error", error)
			.data("menu", "owners");
	}

	@GET
	@Path("/{ownerId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateOwnerForm(@RestPath int ownerId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));

		return ownerForm.data("owner", owner)
			.data("isNew", false)
			.data("errors", Map.of())
			.data("menu", "owners");
	}

	@POST
	@Path("/{ownerId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateOwnerForm(
			@RestPath int ownerId,
			@FormParam("firstName") String firstName,
			@FormParam("lastName") String lastName,
			@FormParam("address") String address,
			@FormParam("city") String city,
			@FormParam("telephone") String telephone) {

		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));

		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);

		Map<String, String> errors = validateOwner(owner);
		if (!errors.isEmpty()) {
			return ownerForm.data("owner", owner)
				.data("isNew", false)
				.data("errors", errors)
				.data("menu", "owners");
		}

		owners.persist(owner);
		return Response.seeOther(
			URI.create("/owners/" + ownerId + "?message=Owner+Values+Updated")).build();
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