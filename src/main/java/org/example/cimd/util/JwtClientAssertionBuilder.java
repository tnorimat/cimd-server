package org.example.cimd.util;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.KeyType;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class JwtClientAssertionBuilder {

    private JWTClaimsSet.Builder claims;

    public JwtClientAssertionBuilder() {
        this.claims = new JWTClaimsSet.Builder();
    }

    public String buildAndSign(JWK jwk) throws Exception {
        JWSAlgorithm alg = (JWSAlgorithm) jwk.getAlgorithm();

        JWSSigner signer;
        if (jwk.getKeyType() == KeyType.RSA) {
            signer = new RSASSASigner((RSAKey) jwk);
        } else {
            signer = new ECDSASigner((ECKey) jwk);
        }

        JWTClaimsSet payload = this.claims.build();
        SignedJWT jws = new SignedJWT(new JWSHeader.Builder(alg).type(JOSEObjectType.JWT).keyID(jwk.getKeyID()).build(),
                payload);
        jws.sign(signer);
        return jws.serialize();

    }

    public JwtClientAssertionBuilder issuer(String issuer) {
        this.claims.issuer(issuer);
        return this;
    }

    public JwtClientAssertionBuilder audience(String audience) {
        this.claims.audience(audience);
        return this;
    }

    public JwtClientAssertionBuilder audience(List<String> audience) {
        this.claims.audience(audience);
        return this;
    }

    public JwtClientAssertionBuilder subject(String subject) {
        this.claims.subject(subject);
        return this;
    }

    public JwtClientAssertionBuilder jti(String jti) {
        this.claims.jwtID(jti);
        return this;
    }

    public JwtClientAssertionBuilder issuedAt(Date iat) {
        this.claims.issueTime(iat);
        return this;
    }

    public JwtClientAssertionBuilder notBefore(Date nbf) {
        this.claims.notBeforeTime(nbf);
        return this;
    }

    public JwtClientAssertionBuilder expirationAfter(int timeUnit, int min) {
        Calendar exp = Calendar.getInstance();
        exp.add(timeUnit, min);
        this.claims.expirationTime(exp.getTime());
        return this;
    }

}
