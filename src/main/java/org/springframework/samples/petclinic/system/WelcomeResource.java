package org.springframework.samples.petclinic.system;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/")
@ApplicationScoped
public class WelcomeResource {

	@Inject
	@Location("welcome")
	Template welcome;

	@GET
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance welcome() {
		return welcome.data("active", "home");
	}

}
