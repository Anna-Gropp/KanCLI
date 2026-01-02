package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Tag;

import java.util.List;

public class TagsResult extends CollectionModelResult<Tag> {

    public TagsResult() {
        super();
    }

    public TagsResult(List<Tag> tags, int total) {
        super(tags);
        this.totalNumberOfResult = total;
    }
}