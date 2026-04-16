package org.springframework.samples.petclinic.owner;

import java.util.List;

/**
 * Simple pagination result holder, replacing Spring Data's Page.
 */
public class PageResult<T> {

	private final List<T> content;

	private final int currentPage;

	private final int totalPages;

	private final long totalElements;

	public PageResult(List<T> content, int currentPage, int totalPages, long totalElements) {
		this.content = content;
		this.currentPage = currentPage;
		this.totalPages = totalPages;
		this.totalElements = totalElements;
	}

	public List<T> getContent() {
		return content;
	}

	public int getCurrentPage() {
		return currentPage;
	}

	public int getTotalPages() {
		return totalPages;
	}

	public long getTotalElements() {
		return totalElements;
	}

	public boolean isEmpty() {
		return content.isEmpty();
	}

}