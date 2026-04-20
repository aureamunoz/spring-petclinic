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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Path("/")
@ApplicationScoped
public class VetResource {

	@Inject
	VetRepository vetRepository;

	@Inject
	@Location("vets/vetList")
	Template vetList;

	@GET
	@Path("vets.html")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showVetList(@QueryParam("page") @DefaultValue("1") int page) {
		Page<Vet> paginated = findPaginated(page);
		List<Vet> listVets = paginated.getContent();
		return vetList.data("active", "vets")
			.data("listVets", listVets)
			.data("currentPage", page)
			.data("totalPages", paginated.getTotalPages())
			.data("totalItems", paginated.getTotalElements());
	}

	@GET
	@Path("vets")
	@Produces(MediaType.APPLICATION_JSON)
	public Vets showResourcesVetList() {
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vetRepository.findAll());
		return vets;
	}

	private Page<Vet> findPaginated(int page) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		return vetRepository.findAll(pageable);
	}

}
