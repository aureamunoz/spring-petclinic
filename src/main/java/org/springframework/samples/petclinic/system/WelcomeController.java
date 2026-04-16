package org.springframework.samples.petclinic.system;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;

@Path("/")
@ApplicationScoped
public class WelcomeController {

	private final Template welcome;

	public WelcomeController(Template welcome) {
		this.welcome = welcome;
	}

	@GET
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance welcome() {
		return welcome.data("activeMenu", "home");
	}

}