package cn.iocoder.yudao.framework.apilog.core.util;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Redacts credentials and authentication transaction values before they enter API logs.
 */
public final class ApiAccessLogSanitizer {

    private static final String UNSAFE_BODY = "[request body omitted: sanitization failed]";

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "passwordhash", "token", "accesstoken", "refreshtoken", "idtoken",
            "clientsecret", "secret", "authorization", "apikey", "credential", "otp",
            "captcha", "sessionid", "sessiontoken", "cookie", "setcookie", "privatekey"
    );

    private static final Set<String> OIDC_SENSITIVE_KEYS = Set.of(
            "code", "authorizationcode", "state", "nonce", "codechallenge", "codeverifier",
            "ticket", "logouttoken", "assertion"
    );

    private ApiAccessLogSanitizer() {
    }

    public static Map<String, Object> sanitizeMap(Map<String, ?> values, String requestUri, String[] additionalKeys) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            if (!isSensitiveKey(key, requestUri, additionalKeys)) {
                result.put(key, value);
            }
        });
        return result;
    }

    public static String sanitizeJson(String json, String requestUri, String[] additionalKeys) {
        if (json == null || json.isBlank()) {
            return json;
        }
        try {
            JsonNode root = JsonUtils.parseTree(json);
            sanitizeJsonNode(root, requestUri, additionalKeys);
            return JsonUtils.toJsonString(root);
        } catch (Exception ignored) {
            return UNSAFE_BODY;
        }
    }

    public static void sanitizeJsonNode(JsonNode node, String requestUri, String[] additionalKeys) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            for (JsonNode child : node) {
                sanitizeJsonNode(child, requestUri, additionalKeys);
            }
            return;
        }
        if (!node.isObject()) {
            return;
        }

        Iterator<Map.Entry<String, JsonNode>> iterator = node.properties().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            if (isSensitiveKey(entry.getKey(), requestUri, additionalKeys)) {
                iterator.remove();
            } else {
                sanitizeJsonNode(entry.getValue(), requestUri, additionalKeys);
            }
        }
    }

    private static boolean isSensitiveKey(String key, String requestUri, String[] additionalKeys) {
        if (key == null) {
            return false;
        }
        String normalizedKey = normalize(key);
        if (additionalKeys != null) {
            for (String additionalKey : additionalKeys) {
                if (normalizedKey.equals(normalize(additionalKey))) {
                    return true;
                }
            }
        }
        if (SENSITIVE_KEYS.contains(normalizedKey)
                || normalizedKey.endsWith("password")
                || normalizedKey.endsWith("passwordhash")
                || normalizedKey.endsWith("token")
                || normalizedKey.endsWith("secret")
                || normalizedKey.endsWith("credential")
                || normalizedKey.endsWith("apikey")) {
            return true;
        }
        return isOidcEndpoint(requestUri) && OIDC_SENSITIVE_KEYS.contains(normalizedKey);
    }

    private static boolean isOidcEndpoint(String requestUri) {
        if (requestUri == null) {
            return false;
        }
        String uri = requestUri.toLowerCase(Locale.ROOT);
        return uri.contains("/oidc/") || uri.contains("/oauth2/") || uri.contains("/auth/sso/");
    }

    private static String normalize(String key) {
        StringBuilder result = new StringBuilder(key.length());
        for (int i = 0; i < key.length(); i++) {
            char value = key.charAt(i);
            if (Character.isLetterOrDigit(value)) {
                result.append(Character.toLowerCase(value));
            }
        }
        return result.toString();
    }

}
