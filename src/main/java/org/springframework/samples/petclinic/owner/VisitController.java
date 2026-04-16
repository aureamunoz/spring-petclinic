package org.springframework.samples.petclinic.owner;

import java.net.URI;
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
 * @author Michael Isvy
 * @author Dave Syer
 * @author Wick Dynex
 */
@Path("/owners/{ownerId}/pets/{petId}/visits")
@ApplicationScoped
public class VisitController {

	private final OwnerRepository owners;

	@Location("pets/createOrUpdateVisitForm")
	Template createOrUpdateVisitForm;

	public VisitController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initNewVisitForm(@PathParam("ownerId") int ownerId,
			@PathParam("petId") int petId) {
		Owner owner = owners.findOwnerById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet with id " + petId + " not found for owner " + ownerId);
		}
		Visit visit = new Visit();
		return createOrUpdateVisitForm.data("owner", owner)
			.data("pet", pet)
			.data("visit", visit)
			.data("errors", new HashMap<String, String>())
			.data("activeMenu", "owners");
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processNewVisitForm(@PathParam("ownerId") int ownerId,
			@PathParam("petId") int petId,
			@FormParam("date") String dateStr,
			@FormParam("description") String description) {
		Owner owner = owners.findOwnerById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet with id " + petId + " not found for owner " + ownerId);
		}

		Map<String, String> errors = new HashMap<>();
		Visit visit = new Visit();

		if (dateStr != null && !dateStr.isBlank()) {
			try {
				visit.setDate(java.time.LocalDate.parse(dateStr));
			}
			catch (Exception e) {
				errors.put("date", "Invalid date format");
			}
		}

		if (description == null || description.isBlank()) {
			errors.put("description", "must not be blank");
		}
		else {
			visit.setDescription(description);
		}

		if (!errors.isEmpty()) {
			return createOrUpdateVisitForm.data("owner", owner)
				.data("pet", pet)
				.data("visit", visit)
				.data("errors", errors)
				.data("activeMenu", "owners");
		}

		pet.addVisit(visit);
		owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

}