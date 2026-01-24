package de.thws.kancli.adapters.in.api.dto;

public class HypermediaResponse<T> {
	private T data;

	public HypermediaResponse() {
	}

	public HypermediaResponse(T data) {
		this.data = data;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
