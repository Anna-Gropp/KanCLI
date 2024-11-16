package de.thws.fiw.backendsystems;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusIntegrationTest
class UniversityWebControllerIT
{
	@BeforeAll
	public static void setup( )
	{
		RestAssured.baseURI = "http://localhost:8080";
	}

	@Test
	void testUniversitiesEndpoint( )
	{
		given( )
			.when( ).get( "/universities" )
			.then( )
			.statusCode( 200 )
			.header( "X-Total-Count", "100" );
	}
}
