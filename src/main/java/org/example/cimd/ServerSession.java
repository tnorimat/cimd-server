package org.example.cimd;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Scope(value = WebApplicationContext.SCOPE_APPLICATION)
public class ServerSession {

    private ConcurrentMap<String, TestClientIdMetadataDocumentRequest> map = new ConcurrentHashMap<>();

    public void setTestClientIdMetadataDocumentRequest(String key, TestClientIdMetadataDocumentRequest testClientIdMetadataDocumentRequest) {
        map.put(key, testClientIdMetadataDocumentRequest);
    }

    public TestClientIdMetadataDocumentRequest getTestClientIdMetadataDocumentRequest(String key) {
        return map.get(key);
    }
}
