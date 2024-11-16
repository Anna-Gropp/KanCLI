package de.thws.fiw.backendsystems;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusIntegrationTest
class UniversityWebControllerIT extends UniversityWebControllerTest
{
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
