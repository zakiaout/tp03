package com.bibliotech.api;

import com.bibliotech.security.Jaas;
import jakarta.ws.rs.ApplicationPath;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.jsonb.JsonBindingFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature;

@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        packages("com.bibliotech.api");
        register(JsonBindingFeature.class);
        register(RolesAllowedDynamicFeature.class);
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, false);
        property(ServerProperties.WADL_FEATURE_DISABLE, true);
        register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(new Jaas()).to(Jaas.class);
            }
        });
    }
}

