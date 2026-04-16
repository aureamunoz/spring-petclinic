package org.springframework.samples.petclinic.vet;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@Path("/vets")
@ApplicationScoped
public class VetController {

	private final VetRepository vetRepository;

	@Location("vets/vetList")
	Template vetList;

	public VetController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	@GET
	@Path("/list")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showVetList(@QueryParam("page") Integer page) {
		if (page == null) {
			page = 1;
		}
		int pageSize = 5;
		List<Vet> listVets = vetRepository.findAllVetsPaginated(page, pageSize);
		long totalItems = vetRepository.countAll();
		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		return vetList.data("listVets", listVets)
			.data("currentPage", page)
			.data("totalPages", totalPages)
			.data("totalItems", totalItems)
			.data("activeMenu", "vets");
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Vets showResourcesVetList() {
		Vets vets = new Vets();
		vets.getVetList().addAll(vetRepository.findAllVets());
		return vets;
	}

}