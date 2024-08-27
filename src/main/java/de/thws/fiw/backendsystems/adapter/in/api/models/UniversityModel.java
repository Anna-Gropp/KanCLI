package de.thws.fiw.backendsystems.adapter.in.api.models;

import jakarta.validation.constraints.NotBlank;

public class UniversityModel extends AbstractModel {
    @NotBlank
    private String universityName;

    @NotBlank
    private String universityCity;

    @NotBlank(message = "Country must not be blank")
    private String universityCountry;

    private Link selfLink;

    public UniversityModel() {
        this.selfLink = new Link();
    }

    public String getUniversityName() {
        return universityName;
    }

    public void setUniversityName(String universityName) {
        this.universityName = universityName;
    }

    public String getUniversityCity() {
        return universityCity;
    }

    public void setUniversityCity(String universityCity) {
        this.universityCity = universityCity;
    }

    public String getUniversityCountry() {
        return universityCountry;
    }

    public void setUniversityCountry(String universityCountry) {
        this.universityCountry = universityCountry;
    }

    public Link getSelfLink() {
        return selfLink;
    }

    public void setSelfLink(Link selfLink) {
        this.selfLink = selfLink;
    }
}
