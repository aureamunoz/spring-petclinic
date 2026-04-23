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
package org.springframework.samples.petclinic.vet;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@ApplicationScoped
@Path("/")
public class VetController {

	@Inject
	VetRepository vetRepository;

	@CheckedTemplate(requireTypeSafeExpressions = false)
	static class Templates {

		static native TemplateInstance vetList(List<Vet> listVets, int currentPage, int totalPages, long totalItems);

	}

	@GET
	@Path("/vets.html")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showVetList(@QueryParam("page") @DefaultValue("1") int page) {
		int pageSize = 5;
		long total = vetRepository.count();
		List<Vet> vets = vetRepository.findPaginated(page - 1, pageSize);
		int totalPages = (int) Math.ceil((double) total / pageSize);
		return Templates.vetList(vets, page, totalPages, total);
	}

	@GET
	@Path("/vets")
	@Produces(MediaType.APPLICATION_JSON)
	public List<Vet> showResourcesVetList() {
		return vetRepository.listAllCached();
	}

}
