package org.springframework.samples.petclinic;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class PetClinicApplication {

	public static void main(String[] args) {
		Quarkus.run(args);
	}

}