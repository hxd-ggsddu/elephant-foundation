package cn.iocoder.yudao.framework.tenant.core.security;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.config.TenantProperties;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.service.TenantFrameworkService;
import cn.iocoder.yudao.framework.web.config.WebProperties;
import cn.iocoder.yudao.framework.web.core.filter.ApiRequestFilter;
import cn.iocoder.yudao.framework.web.core.handler.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;

/**
 * 多租户 Security Web 过滤器
 * 1. 如果是登陆的用户，校验是否有权限访问该租户，避免越权问题。
 * 2. 如果请求未带租户的编号，检查是否是忽略的 URL，否则也不允许访问。
 * 3. 校验租户是合法，例如说被禁用、到期
 *
 * @author 芋道源码
 */
@Slf4j
public class TenantSecurityWebFilter extends ApiRequestFilter {

    private final TenantProperties tenantProperties;

    /**
     * 允许忽略租户的 URL 列表
     *
     * 目的：解决 <a href="https://gitee.com/zhijiantianya/yudao-cloud/issues/ICUQL9">修改配置会导致 @TenantIgnore Controller 接口过滤失效</>
     */
    private final Set<String> ignoreUrls;

    private final AntPathMatcher pathMatcher;

    private final GlobalExceptionHandler globalExceptionHandler;
    private final TenantFrameworkService tenantFrameworkService;

    public TenantSecurityWebFilter(WebProperties webProperties,
                                   TenantProperties tenantProperties,
                                   Set<String> ignoreUrls,
                                   GlobalExceptionHandler globalExceptionHandler,
                                   TenantFrameworkService tenantFrameworkService) {
        super(webProperties);
        this.tenantProperties = tenantProperties;
        this.ignoreUrls = ignoreUrls;
        this.pathMatcher = new AntPathMatcher();
        this.globalExceptionHandler = globalExceptionHandler;
        this.tenantFrameworkService = tenantFrameworkService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Long tenantId = TenantContextHolder.getTenantId();
        // 1. 登陆的用户，校验是否有权限访问该租户，避免越权问题。
        LoginUser user = SecurityFrameworkUtils.getLoginUser();
        if (user != null) {
            // 如果获取不到租户编号，则尝试使用登陆用户的租户编号
            if (tenantId == null) {
                tenantId = user.getTenantId();
                TenantContextHolder.setTenantId(tenantId);
            // 如果传递了租户编号，则进行比对租户编号，避免越权问题
            } else if (!Objects.equals(user.getTenantId(), TenantContextHolder.getTenantId())) {
                log.error("[doFilterInternal][租户({}) User({}/{}) 越权访问租户({}) URL({}/{})]",
                        user.getTenantId(), user.getId(), user.getUserType(),
                        TenantContextHolder.getTenantId(), request.getRequestURI(), request.getMethod());
                ServletUtils.writeJSON(response, CommonResult.error(GlobalErrorCodeConstants.FORBIDDEN.getCode(),
                        "您无权访问该租户的数据"));
                return;
            }
        }

        // Sync client credentials are scoped by the OAuth2 application's configured tenant IDs.
        // Use the reserved tenant 0 for the token record; sync endpoints apply the client scope themselves.
        boolean tenantlessSyncTokenRequest = tenantId == null && isTenantlessSyncTokenRequest(request);
        if (tenantlessSyncTokenRequest) {
            tenantId = 0L;
            TenantContextHolder.setTenantId(tenantId);
        }
        boolean syncClientRequest = isSyncClientRequest(request, user);

        // 如果非允许忽略租户的 URL，则校验租户是否合法
        if (!isIgnoreUrl(request) && !tenantlessSyncTokenRequest && !syncClientRequest) {
            // 2. 如果请求未带租户的编号，不允许访问。
            if (tenantId == null) {
                log.error("[doFilterInternal][URL({}/{}) 未传递租户编号]", request.getRequestURI(), request.getMethod());
                ServletUtils.writeJSON(response, CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST.getCode(),
                        "请求的租户标识未传递，请进行排查"));
                return;
            }
            // 3. 校验租户是合法，例如说被禁用、到期
            try {
                tenantFrameworkService.validTenant(tenantId);
            } catch (Throwable ex) {
                CommonResult<?> result = globalExceptionHandler.allExceptionHandler(request, ex);
                ServletUtils.writeJSON(response, result);
                return;
            }
        } else { // 如果是允许忽略租户的 URL，若未传递租户编号，则默认忽略租户编号，避免报错
            if (tenantId == null) {
                TenantContextHolder.setIgnore(true);
            }
        }
        if (syncClientRequest) {
            TenantContextHolder.setIgnore(true);
        }

        // 继续过滤
        chain.doFilter(request, response);
    }

    private boolean isTenantlessSyncTokenRequest(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())
                || !"/system/oauth2/token".equals(getControllerUri(request))
                || !"client_credentials".equals(request.getParameter("grant_type"))) {
            return false;
        }
        String scope = request.getParameter("scope");
        return scope != null && Arrays.asList(scope.trim().split("\\s+")).contains("sync.read");
    }

    private boolean isSyncClientRequest(HttpServletRequest request, LoginUser user) {
        return user != null && Long.valueOf(0L).equals(user.getId())
                && user.getClientId() != null && !user.getClientId().isBlank()
                && CollUtil.contains(user.getScopes(), "sync.read")
                && pathMatcher.match("/system/sync/**", getControllerUri(request));
    }

    private String getApiUri(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    private String getControllerUri(HttpServletRequest request) {
        String apiUri = getApiUri(request);
        String[] apiPrefixes = {webProperties.getAdminApi().getPrefix(), webProperties.getAppApi().getPrefix()};
        for (String apiPrefix : apiPrefixes) {
            if (apiPrefix == null || apiPrefix.isBlank()) {
                continue;
            }
            String normalizedPrefix = apiPrefix.endsWith("/") && apiPrefix.length() > 1
                    ? apiPrefix.substring(0, apiPrefix.length() - 1) : apiPrefix;
            if (apiUri.equals(normalizedPrefix)) {
                return "/";
            }
            if (apiUri.startsWith(normalizedPrefix + "/")) {
                return apiUri.substring(normalizedPrefix.length());
            }
        }
        return apiUri;
    }

    private boolean isIgnoreUrl(HttpServletRequest request) {
        String apiUri = getApiUri(request);
        // 快速匹配，保证性能
        if (CollUtil.contains(tenantProperties.getIgnoreUrls(), apiUri)
            || CollUtil.contains(ignoreUrls, apiUri)) {
            return true;
        }
        // 逐个 Ant 路径匹配
        for (String url : tenantProperties.getIgnoreUrls()) {
            if (pathMatcher.match(url, apiUri)) {
                return true;
            }
        }
        for (String url : ignoreUrls) {
            if (pathMatcher.match(url, apiUri)) {
                return true;
            }
        }
        return false;
    }

}
