package org.springframework.samples.petclinic.owner;

import java.net.URI;
import java.time.LocalDate;
import java.util.HashMap;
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
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.RestPath;

@Path("/owners/{ownerId:\\d+}/pets/{petId:\\d+}/visits")
@ApplicationScoped
public class VisitResource {

	@Inject
	OwnerRepository owners;

	@Inject
	Validator validator;

	@Inject
	@Location("pets/createOrUpdateVisitForm")
	Template visitForm;

	@GET
	@Path("new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initNewVisitForm(@RestPath int ownerId, @RestPath int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		Visit visit = new Visit();
		return visitForm.data("pet", pet)
			.data("owner", owner)
			.data("visit", visit)
			.data("active", "owners")
			.data("isNew", true)
			.data("errors", Map.of());
	}

	@POST
	@Path("new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_HTML)
	public Object processNewVisitForm(@RestPath int ownerId, @RestPath int petId, @RestForm String date,
			@RestForm String description) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		Visit visit = new Visit();

		if (date != null && !date.isBlank()) {
			try {
				visit.setDate(LocalDate.parse(date));
			}
			catch (Exception e) {
				// invalid date
			}
		}
		visit.setDescription(description);

		Set<ConstraintViolation<Visit>> violations = validator.validate(visit);
		if (!violations.isEmpty()) {
			Map<String, String> errors = new HashMap<>();
			for (ConstraintViolation<Visit> v : violations) {
				errors.put(v.getPropertyPath().toString(), v.getMessage());
			}
			return visitForm.data("pet", pet)
				.data("owner", owner)
				.data("visit", visit)
				.data("active", "owners")
				.data("isNew", true)
				.data("errors", errors);
		}

		pet.addVisit(visit);
		this.owners.save(owner);
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

	private Owner findOwner(int ownerId) {
		return this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
	}

}
