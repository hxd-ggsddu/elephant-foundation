package cn.iocoder.yudao.module.system.service.extension;

import cn.iocoder.yudao.module.system.dal.dataobject.oauth2.OAuth2ClientDO;
import cn.iocoder.yudao.module.system.enums.oauth2.OAuth2ClientConstants;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Component
public class SystemLifecycleExtensions {

    private final ObjectProvider<SystemLifecycleExtension> extensions;

    public SystemLifecycleExtensions(ObjectProvider<SystemLifecycleExtension> extensions) {
        this.extensions = extensions;
    }

    public List<Long> validateOAuth2ClientTenantIds(List<Long> tenantIds) {
        List<Long> result = tenantIds;
        for (SystemLifecycleExtension extension : extensions.orderedStream().toList()) {
            result = extension.validateOAuth2ClientTenantIds(result);
        }
        return result;
    }

    public boolean supportsOidcProvider() {
        return extensions.orderedStream().anyMatch(SystemLifecycleExtension::supportsOidcProvider);
    }

    public boolean requiresOAuth2ClientApiUrl(List<String> scopes, List<Long> tenantIds) {
        return extensions.orderedStream()
                .anyMatch(extension -> extension.requiresOAuth2ClientApiUrl(scopes, tenantIds));
    }

    public boolean isOAuth2ClientRedirectUriAllowed(OAuth2ClientDO client, String redirectUri) {
        List<SystemLifecycleExtension> customValidators = extensions.orderedStream()
                .filter(SystemLifecycleExtension::supportsCustomOAuth2ClientRedirectUriValidation).toList();
        if (!customValidators.isEmpty()) {
            return customValidators.get(0).isOAuth2ClientRedirectUriAllowed(client, redirectUri);
        }
        if (client == null || !StringUtils.hasText(client.getClientApiUrl())) {
            return false;
        }
        String baseUrl = client.getClientApiUrl().trim();
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return Objects.equals(baseUrl + OAuth2ClientConstants.AUTHORIZATION_CALLBACK_PATH, redirectUri);
    }

    public void onTenantDataChanged(Long tenantId) {
        extensions.orderedStream().forEach(extension -> extension.onTenantDataChanged(tenantId));
    }

    public void onTenantScopeChanged(Long tenantId) {
        extensions.orderedStream().forEach(extension -> extension.onTenantScopeChanged(tenantId));
    }

    public void onOAuth2ClientScopeChanged(Long clientId) {
        extensions.orderedStream().forEach(extension -> extension.onOAuth2ClientScopeChanged(clientId));
    }

    public void onOAuth2ClientDeleted(Long clientId) {
        extensions.orderedStream().forEach(extension -> extension.onOAuth2ClientDeleted(clientId));
    }

    public void onCentralLogout(String refreshToken) {
        extensions.orderedStream().forEach(extension -> extension.onCentralLogout(refreshToken));
    }

    public void onUserSessionsRevoked(Long userId, Integer userType, Long tenantId) {
        extensions.orderedStream().forEach(extension -> extension.onUserSessionsRevoked(userId, userType, tenantId));
    }

}
