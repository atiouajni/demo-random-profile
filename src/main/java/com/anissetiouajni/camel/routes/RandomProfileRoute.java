package com.anissetiouajni.camel.routes;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.http.HttpMethods;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class RandomProfileRoute extends RouteBuilder {

	@Inject
    @ConfigProperty(name = "hero.default-id")
    String defaultId;
	
    @Override
    public void configure() throws Exception {
            	
    	// GET /superhero?heroId=42
        from("platform-http:/superhero")
            .routeId("superhero-route")

            // Applique l’ID fourni OU l’ID par défaut
            .setHeader("id", method(this, "getId(${header.id})"))

            // Appel à l’API externe SuperHero
	        .setHeader(Exchange.HTTP_METHOD, constant(HttpMethods.GET))
	        .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .removeHeader(Exchange.HTTP_URI)
	        .toD("https://superheroapi.com/api.php/{{superhero.api.token}}/${header.id}") //?logHttpActivity=true            

            // Log (optionnel)
            .log("SuperHero ID utilisé : ${header.id}");
    }
    
    public String getId(String id) {
    	if (id == null || id.isEmpty()) {
            return defaultId;
        }
        return id;
		
	}
}
