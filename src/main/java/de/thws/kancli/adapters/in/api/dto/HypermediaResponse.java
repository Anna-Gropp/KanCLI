package de.thws.kancli.adapters.in.api.dto;

import java.util.ArrayList;
import java.util.List;

public class HypermediaResponse<T> {
	private T data;
	private List<Link> links = new ArrayList<>();

	public HypermediaResponse() {
	}

	public HypermediaResponse(T data) {
		this.data = data;
	}

	public HypermediaResponse<T> addLink(Link link) {
		this.links.add(link);
		return this;
	}

	public HypermediaResponse<T> addLink(String rel, String href, Method method, String title) {
		return addLink(new Link(rel, href, method, title));
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public List<Link> getLinks() {
		return links;
	}

	public void setLinks(List<Link> links) {
		this.links = links;
	}
}
