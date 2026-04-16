package org.springframework.samples.petclinic.system;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Controller used to showcase what happens when an exception is thrown
 *
 * @author Michael Isvy
 */
@Path("/oups")
@ApplicationScoped
public class CrashController {

	@GET
	@Produces(MediaType.TEXT_HTML)
	public String triggerException() {
		throw new RuntimeException(
				"Expected: controller used to showcase what " + "happens when an exception is thrown");
	}

}