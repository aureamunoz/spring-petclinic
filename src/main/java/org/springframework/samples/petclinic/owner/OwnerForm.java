package org.springframework.samples.petclinic.owner;

import java.util.HashMap;
import java.util.Map;

import jakarta.ws.rs.FormParam;

/**
 * Form bean for Owner creation and update, replacing Spring MVC's @ModelAttribute
 * binding.
 */
public class OwnerForm {

	@FormParam("firstName")
	public String firstName;

	@FormParam("lastName")
	public String lastName;

	@FormParam("address")
	public String address;

	@FormParam("city")
	public String city;

	@FormParam("telephone")
	public String telephone;

	public Map<String, String> validate() {
		Map<String, String> errors = new HashMap<>();
		if (firstName == null || firstName.isBlank()) {
			errors.put("firstName", "must not be blank");
		}
		if (lastName == null || lastName.isBlank()) {
			errors.put("lastName", "must not be blank");
		}
		if (address == null || address.isBlank()) {
			errors.put("address", "must not be blank");
		}
		if (city == null || city.isBlank()) {
			errors.put("city", "must not be blank");
		}
		if (telephone == null || telephone.isBlank()) {
			errors.put("telephone", "must not be blank");
		}
		else if (!telephone.matches("\\d{10}")) {
			errors.put("telephone", "must be a 10-digit number");
		}
		return errors;
	}

	public Owner toOwner() {
		Owner owner = new Owner();
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);
		return owner;
	}

}