package cn.iocoder.yudao.module.system.enums.oauth2;

/**
 * OAuth2.0 客户端的通用枚举
 *
 * @author 芋道源码
 */
public interface OAuth2ClientConstants {

    String CLIENT_ID_DEFAULT = "default";

    String AUTHORIZATION_CALLBACK_PATH = "/system/auth/sso/browser-callback";
    String BACKCHANNEL_LOGOUT_PATH = "/system/auth/sso/backchannel-logout";
    String POST_LOGOUT_CALLBACK_PATH = "/system/auth/sso/browser-logout-callback";
    String SYNC_WEBHOOK_PATH = "/system/sso-sync/webhook";

}
