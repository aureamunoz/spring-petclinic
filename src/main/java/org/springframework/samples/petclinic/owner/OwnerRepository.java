package org.springframework.samples.petclinic.owner;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;

/**
 * Repository class for <code>Owner</code> domain objects.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Wick Dynex
 */
@ApplicationScoped
@Transactional
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

	public PageResult<Owner> findByLastNameStartingWith(String lastName, int page, int pageSize) {
		List<Owner> content = find("lastName like ?1", lastName + "%")
			.page(Page.of(page - 1, pageSize))
			.list();
		long totalElements = find("lastName like ?1", lastName + "%").count();
		int totalPages = (int) Math.ceil((double) totalElements / pageSize);
		return new PageResult<>(content, page, totalPages, totalElements);
	}

	public Optional<Owner> findOwnerById(Integer id) {
		return Optional.ofNullable(find("id", id).firstResult());
	}

	public void save(Owner owner) {
		if (owner.isNew()) {
			persist(owner);
		}
		else {
			getEntityManager().merge(owner);
		}
	}

}