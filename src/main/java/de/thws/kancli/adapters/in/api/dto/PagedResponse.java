package de.thws.kancli.adapters.in.api.dto;

import de.thws.kancli.application.port.out.Page;

import java.util.List;

public class PagedResponse<T> {
	private List<T> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;
	private List<Link> links;

	public static <T, D> PagedResponse<D> from(Page<T> page, List<D> mappedContent, List<Link> links) {
		PagedResponse<D> response = new PagedResponse<>();
		response.setContent(mappedContent);
		response.setPage(page.pageNumber());
		response.setSize(page.pageSize());
		response.setTotalElements(page.totalElements());
		response.setTotalPages(page.totalPages());
		response.setLinks(links);
		return response;
	}

	public List<T> getContent() {
		return content;
	}

	public void setContent(List<T> content) {
		this.content = content;
	}

	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public int getSize() {
		return size;
	}

	public void setSize(int size) {
		this.size = size;
	}

	public long getTotalElements() {
		return totalElements;
	}

	public void setTotalElements(long totalElements) {
		this.totalElements = totalElements;
	}

	public int getTotalPages() {
		return totalPages;
	}

	public void setTotalPages(int totalPages) {
		this.totalPages = totalPages;
	}

	public List<Link> getLinks() {
		return links;
	}

	public void setLinks(List<Link> links) {
		this.links = links;
	}
}
