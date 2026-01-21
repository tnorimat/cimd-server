package org.example;

import org.keycloak.representations.oidc.OIDCClientRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")
public class ServerController {

    private static final Logger logger = LoggerFactory.getLogger(ServerController.class);

    @Autowired
    private ServerSession serverSession;

    @RequestMapping(
            path = "/get-client-id-metadata/{path}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<OIDCClientRepresentation> getClientIdMetadata(@PathVariable(name = "path", required = true) String path) {
        //OIDCClientRepresentation oidcClientRepresentation = new OIDCClientRepresentation();
        //oidcClientRepresentation.setClientId("hogehoge");
        OIDCClientRepresentation oidcClientRepresentation = serverSession.getOIDCClientRepresentation(path);
        logger.info("CIMD Server: retrieved client_id = {}", oidcClientRepresentation.getClientId());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(oidcClientRepresentation);
    }

    @RequestMapping(
            path = "/register-client-id-metadata/{path}",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> registerClientIdMetadata(@PathVariable(name = "path", required = true) String path,
                                                           @RequestBody OIDCClientRepresentation oidcClientRepresentation) {
        logger.info("CIMD Server: registered client_id = {}", oidcClientRepresentation.getClientId());
        serverSession.setOIDCClientRepresentation(path, oidcClientRepresentation);
        return new ResponseEntity<>("client metadata registered successfully", HttpStatus.CREATED);
    }

}
