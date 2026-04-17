package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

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

@Path("/owners/{ownerId}/pets/{petId}/visits")
@ApplicationScoped
public class VisitController {

	@Inject
	OwnerRepository owners;

	@Inject
	@Location("pets/createOrUpdateVisitForm")
	Template visitForm;

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initNewVisitForm(@RestPath int ownerId, @RestPath int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet with id " + petId + " not found for owner " + ownerId);
		}

		Visit visit = new Visit();
		return visitForm.data("owner", owner)
			.data("pet", pet)
			.data("visit", visit)
			.data("errors", Map.of())
			.data("menu", "owners");
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	@Transactional
	public Object processNewVisitForm(
			@RestPath int ownerId,
			@RestPath int petId,
			@FormParam("date") String dateStr,
			@FormParam("description") String description) {

		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet with id " + petId + " not found for owner " + ownerId);
		}

		Visit visit = new Visit();
		if (dateStr != null && !dateStr.isBlank()) {
			try {
				visit.setDate(LocalDate.parse(dateStr));
			}
			catch (Exception e) {
				// keep default date
			}
		}
		visit.setDescription(description);

		Map<String, String> errors = new HashMap<>();
		if (description == null || description.isBlank()) {
			errors.put("description", "must not be blank");
		}

		if (!errors.isEmpty()) {
			return visitForm.data("owner", owner)
				.data("pet", pet)
				.data("visit", visit)
				.data("errors", errors)
				.data("menu", "owners");
		}

		owner.addVisit(petId, visit);
		owners.persist(owner);
		return Response.seeOther(
			URI.create("/owners/" + ownerId + "?message=Your+visit+has+been+booked")).build();
	}

	private Owner findOwner(int ownerId) {
		return owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
	}

}