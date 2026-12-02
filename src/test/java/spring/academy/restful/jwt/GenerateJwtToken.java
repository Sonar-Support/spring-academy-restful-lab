package spring.academy.restful.jwt;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

/**
 * Prints a signed JWT bearer token accepted by the local API to standard
 * output, so it can be used from the command line:
 *
 * <pre>
 * curl -H "Authorization: Bearer $(./gradlew -q generateJwtToken)" http://localhost:8080/accounts
 * </pre>
 *
 * The token carries the default claims defined by {@link TokenGenerator}.
 * Only the token is written to standard output.
 */
public final class GenerateJwtToken {

    private GenerateJwtToken() {
    }

    public static void main(String[] args) throws IOException {
        JwtEncoder encoder = encoder();
        // Use an empty consumer rather than Constants.EMPTY_BUILDER_COMSUMER, which logs to stdout.
        String token = new TokenGenerator(encoder).generate(claims -> { });
        System.out.println(token);
    }

    /**
     * Builds the encoder from the same key pair the application validates tokens with.
     */
    private static JwtEncoder encoder() throws IOException {
        RSAPublicKey publicKey;
        RSAPrivateKey privateKey;
        try (InputStream in = resource("keys/authz.pub")) {
            publicKey = RsaKeyConverters.x509().convert(in);
        }
        try (InputStream in = resource("keys/authz.pem")) {
            privateKey = RsaKeyConverters.pkcs8().convert(in);
        }
        RSAKey key = new RSAKey.Builder(publicKey).privateKey(privateKey).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
    }

    private static InputStream resource(String name) throws IOException {
        InputStream in = GenerateJwtToken.class.getClassLoader().getResourceAsStream(name);
        if (in == null) {
            throw new IOException("Missing classpath resource " + name);
        }
        return in;
    }
}
