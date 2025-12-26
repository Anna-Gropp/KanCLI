package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteTag {
	Result<Void> execute(TagId id);
}