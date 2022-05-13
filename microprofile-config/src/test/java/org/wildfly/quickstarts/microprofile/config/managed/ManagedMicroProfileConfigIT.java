package org.wildfly.quickstarts.microprofile.config.managed;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;

import org.jboss.arquillian.container.test.api.RunAsClient;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.as.arquillian.api.ContainerResource;
import org.jboss.as.arquillian.container.ManagementClient;
import org.junit.Assert;
import org.junit.runner.RunWith;
import org.wildfly.quickstarts.microprofile.config.MicroProfileConfigIT;
import org.wildfly.quickstarts.microprofile.config.custom.CustomPropertiesFileProvider;

/**
 * Simple tests for MicroProfile Config quickstart. Arquillian deploys an WAR archive to the application server, which
 * contains several endpoints exposing injected configuration values and verifies that they are correctly invoked.
 *
 * @author <a href="mstefank@redhat.com">Martin Stefanko</a>
 *
 */
@RunWith(Arquillian.class)
@RunAsClient
public class ManagedMicroProfileConfigIT extends MicroProfileConfigIT {

    @ContainerResource
    private ManagementClient managementClient;

    @Override
    protected URI getHTTPEndpoint() {
        return managementClient.getWebUri();
    }

    /**
     * Tests that /custom-config/reloaded-value returns:
     * - 200 on first invocation and the default value `default` is returned (custom.properties file does not exist)
     * - create `custom.properties` file in the `JBOSS_HOME` directory with the content
     * `custom.provided.prop=FileSystemCustomConfigValue` and verify that /custom-config/reloaded-value returns
     * `FileSystemCustomConfigValue`
     * - change the value of `custom.provided.prop` in the `custom.properties` file and verify that it is returned
     * from /custom-config/reloaded-value
     */

    public void testConfigSourceReloadedValue() throws IOException {
        Path customPropertiesPath = Paths.get(CustomPropertiesFileProvider.getJBossHome() + "/custom.properties");
        Files.deleteIfExists(customPropertiesPath);

        WebTarget target = client
            .target(getHTTPEndpoint())
            .path("/custom-config/reloaded-value");

        Response response =  target.request().get();

        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals("default", response.readEntity(String.class));
        response.close();

        Files.write(customPropertiesPath, "custom.provided.prop=FileSystemCustomConfigValue".getBytes());

        response = target.request().get();
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals("FileSystemCustomConfigValue", response.readEntity(String.class));
        response.close();

        Files.write(customPropertiesPath, "custom.provided.prop=ChangedValue".getBytes());

        response = target.request().get();
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals("ChangedValue", response.readEntity(String.class));
        response.close();

        Files.delete(customPropertiesPath);
    }
}
