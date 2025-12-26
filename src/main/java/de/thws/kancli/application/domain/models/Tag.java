package de.thws.kancli.application.domain.models;

public class Tag {
    private final TagId id;
    private final String name;

    private Tag(TagId id, String name) {
        this.id = id;
        this.name = validateName(name);
    }

    public static Tag createNew(String name) {
        return new Tag(null, name);
    }

    public static Tag reconstitute(TagId id, String name) {
        return new Tag(id, name);
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank() || name.length() < 1 || name.length() > 50) {
            throw new IllegalArgumentException("Tag name must be non-blank and 1-50 characters");
        }
        return name;
    }

    public TagId getId() { return id; }
    public String getName() { return name; }
    
    public boolean hasId() { return id != null; }
}
