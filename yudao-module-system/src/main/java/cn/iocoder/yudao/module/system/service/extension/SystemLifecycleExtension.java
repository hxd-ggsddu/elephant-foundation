package cn.iocoder.yudao.module.system.service.extension;

import cn.iocoder.yudao.module.system.dal.dataobject.oauth2.OAuth2ClientDO;

import java.util.List;

public interface SystemLifecycleExtension {

    default List<Long> validateOAuth2ClientTenantIds(List<Long> tenantIds) {
        return tenantIds;
    }

    default boolean supportsOidcProvider() {
        return false;
    }

    default boolean requiresOAuth2ClientApiUrl(List<String> scopes, List<Long> tenantIds) {
        return false;
    }

    default boolean supportsCustomOAuth2ClientRedirectUriValidation() {
        return false;
    }

    default boolean isOAuth2ClientRedirectUriAllowed(OAuth2ClientDO client, String redirectUri) {
        return false;
    }

    default void onTenantDataChanged(Long tenantId) {
    }

    default void onTenantScopeChanged(Long tenantId) {
    }

    default void onOAuth2ClientScopeChanged(Long clientId) {
    }

    default void onOAuth2ClientDeleted(Long clientId) {
    }

    default void onCentralLogout(String refreshToken) {
    }

    default void onUserSessionsRevoked(Long userId, Integer userType, Long tenantId) {
    }

}
