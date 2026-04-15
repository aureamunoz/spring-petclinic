package org.springframework.samples.petclinic.owner;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

	public Optional<Owner> findByIdOptional(Integer id) {
		Owner owner = findById(id);
		return Optional.ofNullable(owner);
	}

	public List<Owner> findByLastNameStartingWith(String lastName, int pageIndex, int pageSize) {
		return find("lastName like ?1", lastName + "%").page(pageIndex, pageSize).list();
	}

	public long countByLastNameStartingWith(String lastName) {
		return count("lastName like ?1", lastName + "%");
	}

	public Owner save(Owner owner) {
		if (owner.isNew()) {
			persist(owner);
			return owner;
		}
		return getEntityManager().merge(owner);
	}

}