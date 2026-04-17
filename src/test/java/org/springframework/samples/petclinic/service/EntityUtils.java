package org.springframework.samples.petclinic.service;

import org.springframework.samples.petclinic.model.BaseEntity;

import java.util.Collection;

public abstract class EntityUtils {

	public static <T extends BaseEntity> T getById(Collection<T> entities, Class<T> entityClass, int entityId) {
		for (T entity : entities) {
			if (entity.getId() != null && entity.getId() == entityId && entityClass.isInstance(entity)) {
				return entity;
			}
		}
		throw new RuntimeException(
				"Entity of type " + entityClass.getName() + " with id " + entityId + " was not found");
	}

}