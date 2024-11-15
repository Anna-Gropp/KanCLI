package de.thws.fiw.backendsystems.application.domain.models;

public class University
{
    private UniversityId id;
    private String universityName;
    private String universityCity;
    private String universityCountry;

    public University( )
    {
        this.id = new UniversityId( );
    }

    public UniversityId getId( )
    {
        return id;
    }

    public void setId( UniversityId id )
    {
        this.id = id;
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
}
