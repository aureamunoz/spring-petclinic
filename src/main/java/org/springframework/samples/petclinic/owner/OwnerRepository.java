package org.springframework.samples.petclinic.owner;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

	public List<Owner> findByLastNameStartingWith(String lastName, int page, int size) {
		PanacheQuery<Owner> query = find("lastName LIKE ?1", Sort.by("lastName"), lastName + "%");
		return query.page(Page.of(page, size)).list();
	}

	public long countByLastNameStartingWith(String lastName) {
		return count("lastName LIKE ?1", lastName + "%");
	}

	public Optional<Owner> findByIdOptional(Integer id) {
		Owner owner = findById(id);
		return Optional.ofNullable(owner);
	}

}