package org.example.cimd;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.keycloak.representations.oidc.OIDCClientRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@AutoConfigureMockMvc
public class RestApiIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void cimdOk() throws Exception {
        OIDCClientRepresentation oidcClient = new OIDCClientRepresentation();
        oidcClient.setClientId("https://org.example.com/cimd/client");
        String cacheControlHeaderValue = "max-age=90";
        String command = null;
        ResultActions response = registerCimd("xyz", oidcClient, cacheControlHeaderValue, command);
        response.andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    void cimdNotFound() throws Exception {
        // not registered
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get("/get-client-id-metadata/xyz"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());

        // by command
        OIDCClientRepresentation oidcClient = new OIDCClientRepresentation();
        oidcClient.setClientId("https://org.example.com/cimd/client");
        String cacheControlHeaderValue = "max-age=90";
        String command = "NotFound";
        response = registerCimd("xyz", oidcClient, cacheControlHeaderValue, command);
        response = mockMvc.perform(MockMvcRequestBuilders.get("/get-client-id-metadata/xyz"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void cimdNotModified() throws Exception {
        // by command
        OIDCClientRepresentation oidcClient = new OIDCClientRepresentation();
        oidcClient.setClientId("https://org.example.com/cimd/client");
        String cacheControlHeaderValue = "max-age=90";
        String command = "NotModified";
        ResultActions response = registerCimd("xyz", oidcClient, cacheControlHeaderValue, command);
        response = mockMvc.perform(MockMvcRequestBuilders.get("/get-client-id-metadata/xyz"))
                .andExpect(MockMvcResultMatchers.status().isNotModified());
    }

    @Test
    void cimdMalformedResponse() throws Exception {
        // by command
        OIDCClientRepresentation oidcClient = new OIDCClientRepresentation();
        oidcClient.setClientId("https://org.example.com/cimd/client");
        String cacheControlHeaderValue = "max-age=90";
        String command = "MalformedResponse";
        ResultActions response = registerCimd("xyz", oidcClient, cacheControlHeaderValue, command);
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/get-client-id-metadata/xyz"))
                .andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
        String oidcClientString = mvcResult.getResponse().getContentAsString();
        //objectMapper.readValues(oidcClientString, OIDCClientRepresentation.class);
    }

    private ResultActions registerCimd(String path, OIDCClientRepresentation oidcClient, String cacheControlHeaderValue, String command) throws Exception {
        String oidcClientString = objectMapper.writeValueAsString(objectMapper);

        return mockMvc.perform(MockMvcRequestBuilders.post("/register-client-id-metadata/xyz")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("cacheControlHeaderValue", cacheControlHeaderValue)
                        .param("command", command)
                        .content(oidcClientString));
    }
}
