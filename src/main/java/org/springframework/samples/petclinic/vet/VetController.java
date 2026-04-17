package org.springframework.samples.petclinic.vet;

import java.util.List;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/vets")
@ApplicationScoped
public class VetController {

	@Inject
	VetRepository vetRepository;

	@Inject
	@Location("vets/vetList")
	Template vetListTemplate;

	@GET
	@Path("/list")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showVetList(@QueryParam("page") @DefaultValue("1") int page) {
		int pageSize = 5;
		List<Vet> listVets = vetRepository.findAllVets(page - 1, pageSize);
		long totalItems = vetRepository.countAllVets();
		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		return vetListTemplate.data("menu", "vets")
			.data("currentPage", page)
			.data("totalPages", totalPages)
			.data("totalItems", totalItems)
			.data("listVets", listVets);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Vets showResourcesVetList() {
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vetRepository.findAllVets());
		return vets;
	}

}