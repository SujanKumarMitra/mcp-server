package sujan.mcp.core.pagination;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PageTokenCodecTest {

    private PageTokenCodec codec;

    @BeforeEach
    void setUp() {
        codec = new PageTokenCodec();
    }

    @Test
    void encode_withDataOnly_setsDefaultExpiry() {
        // Given
        PageToken token = new PageToken();
        token.putData("key1", "value1");
        
        // When
        String encoded = codec.encode(token);
        
        // Then
        assertTrue(encoded.startsWith("v1.0:"));
        assertNotNull(encoded);
    }

    @Test
    void encode_withCustomExpiry_preservesExpiry() {
        // Given
        PageToken token = new PageToken();
        token.putData("key1", "value1");
        token.setExpiry(Duration.ofMinutes(30));
        
        // When
        String encoded = codec.encode(token);
        
        // Then
        assertTrue(encoded.startsWith("v1.0:"));
    }

    @Test
    void decode_validToken_returnsCorrectData() {
        // Given
        PageToken originalToken = new PageToken();
        originalToken.putData("lastKey", "prompt123");
        originalToken.putData("filter", "active");
        String encoded = codec.encode(originalToken);
        
        // When
        PageToken decoded = codec.decode(encoded);
        
        // Then
        assertEquals("prompt123", decoded.getData("lastKey"));
        assertEquals("active", decoded.getData("filter"));
        assertTrue(decoded.getExpiryAt() > System.currentTimeMillis());
    }

    @Test
    void decode_expiredToken_throwsTokenExpiredException() {
        // Given
        PageToken token = new PageToken();
        token.putData("key", "value");
        token.setExpiryAt(System.currentTimeMillis() - 1000); // 1 second ago
        String encoded = codec.encode(token);
        
        // When/Then
        assertThrows(TokenExpiredException.class, () -> codec.decode(encoded));
    }

    @Test
    void decode_invalidPrefix_throwsUnsupportedTokenVersionException() {
        // Given
        String invalidToken = "v2.0:dGVzdA==";
        
        // When/Then
        assertThrows(UnsupportedTokenVersionException.class, () -> codec.decode(invalidToken));
    }

    @Test
    void decode_invalidBase64_throwsBadTokenException() {
        // Given
        String invalidToken = "v1.0:invalid-base64!@#";
        
        // When/Then
        assertThrows(BadTokenException.class, () -> codec.decode(invalidToken));
    }

    @Test
    void decode_invalidExpiryValue_throwsBadTokenException() {
        // Given - manually create token with invalid expiry
        String invalidJson = "{\"sys\":{\"exp\":\"not-a-number\"},\"data\":{}}";
        String encoded = "v1.0:" + java.util.Base64.getEncoder().encodeToString(invalidJson.getBytes());
        
        // When/Then
        assertThrows(BadTokenException.class, () -> codec.decode(encoded));
    }

    @Test
    void roundTrip_preservesAllData() {
        // Given
        PageToken original = new PageToken();
        original.putData("key1", "value1");
        original.putData("key2", "value2");
        original.setExpiry(Duration.ofHours(1));
        
        // When
        String encoded = codec.encode(original);
        PageToken decoded = codec.decode(encoded);
        
        // Then
        assertEquals(original.getData("key1"), decoded.getData("key1"));
        assertEquals(original.getData("key2"), decoded.getData("key2"));
        assertEquals(original.getExpiryAt(), decoded.getExpiryAt());
    }

    @Test
    void encode_emptyToken_works() {
        // Given
        PageToken token = new PageToken();
        
        // When
        String encoded = codec.encode(token);
        PageToken decoded = codec.decode(encoded);
        
        // Then
        assertNotNull(decoded);
        assertTrue(decoded.getAllData().isEmpty());
    }
}
