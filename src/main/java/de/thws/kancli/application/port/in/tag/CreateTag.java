package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.port.in.Result;

public interface CreateTag {
	Result<Tag> execute(String name);
}