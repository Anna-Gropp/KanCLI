package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Tag;

public class TagResult extends SingleModelResult<Tag> {

    public TagResult() {
        super();
    }

    public TagResult(final Tag tag) {
        super(tag);
    }
}