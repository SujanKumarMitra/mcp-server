package sujan.mcp.core.pagination;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PaginationConstants;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Encodes and decodes pagination tokens to/from opaque strings.
 * Tokens are versioned, base64-encoded JSON with automatic expiry management.
 */
@Slf4j
public class PageTokenCodec {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Encodes a page token into an opaque string.
     * Automatically sets default expiry if not already set.
     * 
     * @param token the token to encode
     * @return the encoded token string (format: "v1.0:base64data")
     * @throws BadTokenException if encoding fails
     */
    @NonNull
    public String encode(@NonNull PageToken token) {
        try {
            // Set expiry if not already set
            if (token.getExpiryAt() == PaginationConstants.EXPIRY_NOT_SET) {
                token.setExpiry(Duration.ofHours(PaginationConstants.DEFAULT_TTL_HOURS));
            }
            
            Map<String, Object> tokenMap = new HashMap<>();
            tokenMap.put(PaginationConstants.SYSTEM_KEY, token.getSystemFields());
            tokenMap.put(PaginationConstants.DATA_KEY, token.getAllData());
            
            String json = objectMapper.writeValueAsString(tokenMap);
            String encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
            return PaginationConstants.VERSION_PREFIX + encoded;
        } catch (Exception e) {
            throw new BadTokenException("Failed to encode token: " + e.getMessage());
        }
    }
    
    /**
     * Decodes an opaque token string back into a page token.
     * Validates version prefix and expiry timestamp.
     * 
     * @param encodedToken the encoded token string
     * @return the decoded page token
     * @throws UnsupportedTokenVersionException if version prefix is not recognized
     * @throws TokenExpiredException if the token has expired
     * @throws BadTokenException if decoding fails
     */
    @NonNull
    public PageToken decode(@NonNull String encodedToken) {
        try {
            log.info("Decoding token: {}", encodedToken);
            if (!encodedToken.startsWith(PaginationConstants.VERSION_PREFIX)) {
                throw new UnsupportedTokenVersionException("unknown");
            }
            
            String base64Data = encodedToken.substring(PaginationConstants.VERSION_PREFIX.length());
            String json = new String(Base64.getDecoder().decode(base64Data), StandardCharsets.UTF_8);
            
            TypeReference<Map<String, Object>> typeRef = new TypeReference<Map<String, Object>>() {};
            Map<String, Object> tokenMap = objectMapper.readValue(json, typeRef);
            
            PageToken token = createTokenFromMap(tokenMap);
            
            if (token.isExpired()) {
                throw new TokenExpiredException("Token expired at " + token.getExpiryAt());
            }

            log.info("Decoded token: {}", token);
            return token;
        } catch (TokenExpiredException | UnsupportedTokenVersionException e) {
            throw e;
        } catch (Exception e) {
            throw new BadTokenException("Failed to decode token: " + e.getMessage());
        }
    }
    
    /**
     * Creates a page token from the decoded JSON map.
     * 
     * @param tokenMap the decoded token structure
     * @return the reconstructed page token
     * @throws BadTokenException if expiry value is invalid
     */
    @SuppressWarnings("unchecked")
    private PageToken createTokenFromMap(Map<String, Object> tokenMap) {
        log.info("Creating new token: {}", tokenMap);
        PageToken token = new PageToken();
        
        Map<String, String> systemFields = (Map<String, String>) tokenMap.get(PaginationConstants.SYSTEM_KEY);
        if (systemFields != null && systemFields.containsKey(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT)) {
            try {
                token.setExpiryAt(Long.parseLong(systemFields.get(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT)));
            } catch (NumberFormatException e) {
                throw new BadTokenException("Invalid expiry value in token");
            }
        }
        
        Map<String, String> dataFields = (Map<String, String>) tokenMap.get(PaginationConstants.DATA_KEY);
        if (dataFields != null) {
            dataFields.forEach(token::putData);
        }

        log.info("Created new token: {}", token);
        return token;
    }
}
