package org.smartcampus.api;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

public class Main {
    public static final String BASE_URI = "http://localhost:8080/api/v1/";

    public static HttpServer startServer() {
        // Scans the package for JAX-RS resources and providers
        final ResourceConfig rc = new ResourceConfig().packages("org.smartcampus.api");
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) throws Exception {
        final HttpServer server = startServer();
        System.out.println(String.format("Jersey app started with endpoints available at %s\nHit Ctrl-C to stop it...", BASE_URI));

        // Keeps the server thread alive
        Thread.currentThread().join();
    }
}