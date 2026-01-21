package org.example;

import org.keycloak.representations.oidc.OIDCClientRepresentation;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Scope(value = WebApplicationContext.SCOPE_APPLICATION)
public class ServerSession {

    private ConcurrentMap<String, OIDCClientRepresentation> map = new ConcurrentHashMap<>();

    public void setOIDCClientRepresentation(String key, OIDCClientRepresentation oidcClientRepresentation) {
        map.put(key, oidcClientRepresentation);
    }

    public OIDCClientRepresentation getOIDCClientRepresentation(String key) {
        return map.get(key);
    }
}
