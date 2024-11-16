package de.thws.fiw.backendsystems.adapters.in.api.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement( name = "university" )
public class UniversityDTO extends AbstractDataTransferObject
{
	@NotBlank( message = "University name must not be blank")
	private String universityName;

	@NotBlank( message = "City must not be blank")
	private String universityCity;

	@NotBlank( message = "Country must not be blank" )
	private String universityCountry;

	public UniversityDTO( )
	{
		super( );
	}

	public String getUniversityName( )
	{
		return universityName;
	}

	public void setUniversityName( String universityName )
	{
		this.universityName = universityName;
	}

	public String getUniversityCity( )
	{
		return universityCity;
	}

	public void setUniversityCity( String universityCity )
	{
		this.universityCity = universityCity;
	}

	public String getUniversityCountry( )
	{
		return universityCountry;
	}

	public void setUniversityCountry( String universityCountry )
	{
		this.universityCountry = universityCountry;
	}

}
