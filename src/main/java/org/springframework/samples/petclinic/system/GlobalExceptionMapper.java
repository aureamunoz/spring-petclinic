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
package org.springframework.samples.petclinic.system;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Maps runtime exceptions to HTML error pages.
 */
@ApplicationScoped
public class GlobalExceptionMapper {

	@CheckedTemplate(requireTypeSafeExpressions = false)
	public static class Templates {

		public static native TemplateInstance error(int status, String message);

	}

	@ServerExceptionMapper
	public Response handleNotFoundException(NotFoundException ex) {
		String html = Templates.error(404, ex.getMessage()).render();
		return Response.status(404).entity(html).type(MediaType.TEXT_HTML).build();
	}

	@ServerExceptionMapper
	public Response handleRuntimeException(RuntimeException ex) {
		String html = Templates.error(500, ex.getMessage()).render();
		return Response.status(500).entity(html).type(MediaType.TEXT_HTML).build();
	}

}
