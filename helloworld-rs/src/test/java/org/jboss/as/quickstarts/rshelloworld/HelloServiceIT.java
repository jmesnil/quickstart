/*
 * JBoss, Home of Professional Open Source
 * Copyright 2015, Red Hat, Inc. and/or its affiliates, and individual
 * contributors by the @authors tag. See the copyright.txt in the
 * distribution for a full listing of individual contributors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jboss.as.quickstarts.rshelloworld;

import static org.junit.Assert.assertEquals;

import java.net.URI;
import java.net.URISyntaxException;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.Response;

import org.junit.Test;

public class HelloServiceIT {

    protected URI getHTTPEndpoint() {
        String host = System.getenv("SERVER_HOST");
        if (host == null) {
            host = "http://localhost:8080";
        }
        try {
            return new URI(host);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testHelloWorldJSON() {

        Client client = ClientBuilder.newClient();
        try {
            Response response = client
                    .target(getHTTPEndpoint())
                    .path("/rest/json")
                    .request()
                    .get();

            assertEquals(200, response.getStatus());
            assertEquals("{\"result\":\"Hello World!\"}", response.readEntity(String.class));

        } finally {
            client.close();
        }
    }

    @Test
    public void testHelloWorldJXML() {

        Client client = ClientBuilder.newClient();
        try {
            Response response = client
                    .target(getHTTPEndpoint())
                    .path("/rest/xml")
                    .request()
                    .get();

            assertEquals(200, response.getStatus());
            assertEquals("<xml><result>Hello World!</result></xml>", response.readEntity(String.class));

        } finally {
            client.close();
        }
    }
}
