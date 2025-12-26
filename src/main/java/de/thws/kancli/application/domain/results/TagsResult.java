package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Tag;

import java.util.List;

public class TagsResult extends CollectionModelResult<Tag> {

    public TagsResult() {
        super();
    }

    public TagsResult(final List<Tag> tags) {
        super(tags);
    }
}