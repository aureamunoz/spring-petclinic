package org.springframework.samples.petclinic.system;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class ErrorMapper {

	@Inject
	@Location("error")
	Template error;

	@ServerExceptionMapper
	public Response handleException(Exception exception) {
		int status = 500;
		if (exception instanceof NotFoundException) {
			status = 404;
		}
		return Response.status(status)
			.entity(error.data("active", "error").data("status", status).data("message", exception.getMessage())
				.render())
			.type(MediaType.TEXT_HTML_TYPE)
			.build();
	}

}
