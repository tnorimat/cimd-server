package org.example.cimd;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.cimd.config.ServerConfig;
import org.example.cimd.util.CryptoUtil;
import org.example.cimd.util.JwkProvider;
import org.example.cimd.util.JwtClientAssertionBuilder;
import org.keycloak.representations.oidc.OIDCClientRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/")
public class ServerController {

    private static final Logger logger = LoggerFactory.getLogger(ServerController.class);

    @Autowired
    private ServerSession serverSession;

    @Autowired
    private JwkProvider jwkProvider;

    @Autowired
    private ServerConfig serverConfig;

    @Value("${server.port}")
    private int port;

    @RequestMapping(
            path = "/get-client-id-metadata/{path}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getClientIdMetadata(@PathVariable(name = "path", required = true) String path) {
        TestClientIdMetadataDocumentRequest testClientIdMetadataDocumentRequest = serverSession.getTestClientIdMetadataDocumentRequest(path);

        if (testClientIdMetadataDocumentRequest == null) {
            return ResponseEntity.notFound().build();
        }

        OIDCClientRepresentation oidcClientRepresentation = testClientIdMetadataDocumentRequest.getOidcClientRepresentation();
        String rawCacheControlHeaderValue = testClientIdMetadataDocumentRequest.getRawCacheControlHeaderValue();
        String command = testClientIdMetadataDocumentRequest.getCommand();

        logger.info("CIMD Server: get client_id = {}", oidcClientRepresentation.getClientId());
        logger.info("CIMD Server: cache-control = {}", rawCacheControlHeaderValue);
        logger.info("CIMD Server: COMMAND = {}", command);

        if ("NotModified".equals(command)) {
            ResponseEntity.BodyBuilder builder = ResponseEntity.status(304);
            if (rawCacheControlHeaderValue != null) {
                builder.header("Cache-Control", rawCacheControlHeaderValue);
            }
            return builder.build();
        } else if ("NotFound".equals(command)) {
            return ResponseEntity.notFound().build();
        } else if ("MalformedResponse".equals(command)) {
            String json = "{\"nullone\":null, \"emptyone\":\"\", \"blankone\": \" \", \"withvalue\" : \"my value\", \"withbooleanvalue\" : true, \"withnumbervalue\" : 10}";
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode;
            try {
                jsonNode = mapper.readTree(json);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            ResponseEntity.BodyBuilder builder = ResponseEntity.ok();
            if (rawCacheControlHeaderValue != null) {
                builder.header("Cache-Control", rawCacheControlHeaderValue);
            }
            return builder.body(jsonNode);
        }

        ResponseEntity.BodyBuilder builder = ResponseEntity.ok();
        if (rawCacheControlHeaderValue != null) {
            builder.header("Cache-Control", rawCacheControlHeaderValue);
        }

        return builder.body(oidcClientRepresentation);
    }

    @RequestMapping(
            path = "/register-client-id-metadata/{path}",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> registerClientIdMetadata(@PathVariable(name = "path", required = true) String path,
                                                           @RequestParam(name = "cacheControlHeaderValue", required = false)  String cacheControlHeaderValue,
                                                           @RequestParam(name = "command", required = false)  String command,
                                                           @RequestBody OIDCClientRepresentation oidcClientRepresentation) {
        logger.info("CIMD Server: registered client_id = {}", oidcClientRepresentation.getClientId());
        serverSession.setTestClientIdMetadataDocumentRequest(path, new TestClientIdMetadataDocumentRequest(oidcClientRepresentation, cacheControlHeaderValue, command));
        return new ResponseEntity<>("client metadata registered successfully", HttpStatus.CREATED);
    }

    @RequestMapping(
            path = "/logo/{path}",
            method = RequestMethod.GET,
            produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getPngImage(@PathVariable(name = "path", required = true) String path) throws IOException {
        Path imagePath = Paths.get("src/main/resources/static/image.png");
        byte[] imageBytes = Files.readAllBytes(imagePath);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(imageBytes);
    }

    @RequestMapping("/jwk-set")
    @ResponseBody
    public Map<String, Object> jwkSet() {
        return jwkProvider.getJWKSetEndpoint();
    }

    @RequestMapping(
            path = "/get-jwt-client-assertion/{path}",
            method = RequestMethod.GET)
    @ResponseBody
    public String getJwtClientAssertion(@PathVariable(name = "path", required = true) String path) throws Exception {
        String client_id = "http://localhost:" + this.port + "/get-client-id-metadata/" + path;
        String requestJwt = new JwtClientAssertionBuilder()
                .issuer(client_id)
                .subject(client_id)
                .audience(serverConfig.getTokenEndpoint())
                .jti(CryptoUtil.generateRandomUUID())
                .issuedAt(new Date())
                .expirationAfter(Calendar.MINUTE, 5)
                .buildAndSign(jwkProvider.getJwk());
        return requestJwt;
    }


}
