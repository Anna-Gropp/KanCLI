package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.port.in.Result;

public interface GetTag {
	Result<Tag> execute(TagId id);
}