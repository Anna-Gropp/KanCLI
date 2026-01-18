package de.thws.kancli.adapters.in.api.mappers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

public abstract class BaseDTOMapper<D, R> {

	public abstract R toDTO(D domain);

	public List<R> toDTOList(List<D> domains) {
		return domains == null ? List.of() : domains.stream().map(this::toDTO).toList();
	}

	protected Instant toInstant(LocalDateTime ldt) {
		return ldt == null ? null : ldt.toInstant(ZoneOffset.UTC);
	}
}
