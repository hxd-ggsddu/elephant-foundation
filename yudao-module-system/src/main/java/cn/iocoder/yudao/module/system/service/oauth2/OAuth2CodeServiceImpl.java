package cn.iocoder.yudao.module.system.service.oauth2;

import cn.hutool.core.util.IdUtil;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.oauth2.OAuth2CodeDO;
import cn.iocoder.yudao.module.system.dal.mysql.oauth2.OAuth2CodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.OAUTH2_CODE_EXPIRE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.OAUTH2_CODE_NOT_EXISTS;
import static cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * OAuth2.0 授权码 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class OAuth2CodeServiceImpl implements OAuth2CodeService {

    /**
     * 授权码的过期时间，默认 5 分钟
     */
    private static final Integer TIMEOUT = 5 * 60;

    @Resource
    private OAuth2CodeMapper oauth2CodeMapper;

    @Override
    public OAuth2CodeDO createAuthorizationCode(Long userId, Integer userType, String clientId,
                                                List<String> scopes, String redirectUri, String state) {
        return createAuthorizationCode(userId, userType, clientId, scopes, redirectUri, state,
                null, null, null, null, null);
    }

    @Override
    public OAuth2CodeDO createAuthorizationCode(Long userId, Integer userType, String clientId,
                                                List<String> scopes, String redirectUri, String state,
                                                String codeChallenge, String codeChallengeMethod, String nonce, String sid,
                                                String centralRefreshToken) {
        OAuth2CodeDO codeDO = new OAuth2CodeDO().setCode(generateCode())
                .setUserId(userId).setUserType(userType)
                .setClientId(clientId).setScopes(scopes)
                .setExpiresTime(LocalDateTime.now().plusSeconds(TIMEOUT))
                .setRedirectUri(redirectUri).setState(state)
                .setCodeChallenge(codeChallenge).setCodeChallengeMethod(codeChallengeMethod)
                .setNonce(nonce).setSid(sid).setCentralRefreshToken(centralRefreshToken);
        oauth2CodeMapper.insert(codeDO);
        return codeDO;
    }

    @Override
    public OAuth2CodeDO consumeAuthorizationCode(String code) {
        OAuth2CodeDO codeDO = oauth2CodeMapper.selectByCode(code);
        if (codeDO == null) {
            throw exception(OAUTH2_CODE_NOT_EXISTS);
        }
        if (DateUtils.isExpired(codeDO.getExpiresTime())) {
            throw exception(OAUTH2_CODE_EXPIRE);
        }
        if (oauth2CodeMapper.deleteById(codeDO.getId()) != 1) {
            throw exception(OAUTH2_CODE_NOT_EXISTS);
        }
        return codeDO;
    }

    @Override
    public OAuth2CodeDO consumeAuthorizationCode(String code, String clientId, String redirectUri,
                                                String state, String codeVerifier, boolean requireState,
                                                boolean requirePkce) {
        OAuth2CodeDO codeDO = oauth2CodeMapper.selectByCode(code);
        if (codeDO == null) {
            throw exception(OAUTH2_CODE_NOT_EXISTS);
        }
        if (DateUtils.isExpired(codeDO.getExpiresTime())) {
            throw exception(OAUTH2_CODE_EXPIRE);
        }
        if (!java.util.Objects.equals(clientId, codeDO.getClientId())) {
            throw exception0(BAD_REQUEST.getCode(), "授权码客户端不匹配");
        }
        if (!java.util.Objects.equals(redirectUri, codeDO.getRedirectUri())) {
            throw exception0(BAD_REQUEST.getCode(), "授权码回调地址不匹配");
        }
        if (requireState && !java.util.Objects.equals(state == null ? "" : state,
                codeDO.getState() == null ? "" : codeDO.getState())) {
            throw exception0(BAD_REQUEST.getCode(), "授权码 state 不匹配");
        }
        if (requirePkce || codeDO.getCodeChallenge() != null) {
            if (!"S256".equals(codeDO.getCodeChallengeMethod()) || codeVerifier == null
                    || !codeVerifier.matches("[A-Za-z0-9._~-]{43,128}")) {
                throw exception0(BAD_REQUEST.getCode(), "PKCE code_verifier 无效");
            }
            String verifierChallenge = Base64.getUrlEncoder().withoutPadding().encodeToString(sha256(codeVerifier));
            if (!MessageDigest.isEqual(verifierChallenge.getBytes(StandardCharsets.US_ASCII),
                    codeDO.getCodeChallenge().getBytes(StandardCharsets.US_ASCII))) {
                throw exception0(BAD_REQUEST.getCode(), "PKCE code_verifier 不匹配");
            }
        }
        if (oauth2CodeMapper.deleteById(codeDO.getId()) != 1) {
            throw exception(OAUTH2_CODE_NOT_EXISTS);
        }
        return codeDO;
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.US_ASCII));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private static String generateCode() {
        return IdUtil.fastSimpleUUID();
    }

}
