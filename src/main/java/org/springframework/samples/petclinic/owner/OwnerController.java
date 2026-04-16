package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Wick Dynex
 */
@Path("/owners")
@ApplicationScoped
public class OwnerController {

	private final OwnerRepository owners;

	@Location("owners/createOrUpdateOwnerForm")
	Template createOrUpdateOwnerForm;

	@Location("owners/findOwners")
	Template findOwners;

	@Location("owners/ownersList")
	Template ownersList;

	@Location("owners/ownerDetails")
	Template ownerDetails;

	public OwnerController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm() {
		Owner owner = new Owner();
		return createOrUpdateOwnerForm.data("owner", owner)
			.data("errors", new HashMap<String, String>())
			.data("activeMenu", "owners");
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processCreationForm(@BeanParam OwnerForm form) {
		Map<String, String> errors = form.validate();

		if (!errors.isEmpty()) {
			Owner owner = form.toOwner();
			return createOrUpdateOwnerForm.data("owner", owner)
				.data("errors", errors)
				.data("error", "There was an error in creating the owner.")
				.data("activeMenu", "owners");
		}

		Owner owner = form.toOwner();
		owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
	}

	@GET
	@Path("/find")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initFindForm() {
		return findOwners.data("owner", new Owner())
			.data("errors", new HashMap<String, String>())
			.data("activeMenu", "owners");
	}

	@GET
	@Produces(MediaType.TEXT_HTML)
	public Object processFindForm(@QueryParam("page") Integer page,
			@QueryParam("lastName") String lastName) {
		if (page == null) {
			page = 1;
		}
		if (lastName == null) {
			lastName = "";
		}

		PageResult<Owner> ownersResults = owners.findByLastNameStartingWith(lastName, page, 5);

		if (ownersResults.isEmpty()) {
			Map<String, String> errors = new HashMap<>();
			errors.put("lastName", "not found");
			Owner owner = new Owner();
			owner.setLastName(lastName);
			return findOwners.data("owner", owner).data("errors", errors)
				.data("activeMenu", "owners");
		}

		if (ownersResults.getTotalElements() == 1) {
			Owner owner = ownersResults.getContent().get(0);
			return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
		}

		return ownersList.data("listOwners", ownersResults.getContent())
			.data("currentPage", page)
			.data("totalPages", ownersResults.getTotalPages())
			.data("totalItems", ownersResults.getTotalElements())
			.data("activeMenu", "owners");
	}

	@GET
	@Path("/{ownerId}")
	@Produces(MediaType.TEXT_HTML)
	public Object showOwner(@PathParam("ownerId") int ownerId) {
		Optional<Owner> optionalOwner = owners.findOwnerById(ownerId);
		Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
				"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
		return ownerDetails.data("owner", owner).data("activeMenu", "owners");
	}

	@GET
	@Path("/{ownerId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateOwnerForm(@PathParam("ownerId") int ownerId) {
		Owner owner = owners.findOwnerById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		return createOrUpdateOwnerForm.data("owner", owner)
			.data("errors", new HashMap<String, String>())
			.data("activeMenu", "owners");
	}

	@POST
	@Path("/{ownerId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processUpdateOwnerForm(@PathParam("ownerId") int ownerId,
			@BeanParam OwnerForm form) {
		Map<String, String> errors = form.validate();

		if (!errors.isEmpty()) {
			Owner owner = form.toOwner();
			owner.setId(ownerId);
			return createOrUpdateOwnerForm.data("owner", owner)
				.data("errors", errors)
				.data("error", "There was an error in updating the owner.")
				.data("activeMenu", "owners");
		}

		Owner owner = owners.findOwnerById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found"));
		owner.setFirstName(form.firstName);
		owner.setLastName(form.lastName);
		owner.setAddress(form.address);
		owner.setCity(form.city);
		owner.setTelephone(form.telephone);
		owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

}