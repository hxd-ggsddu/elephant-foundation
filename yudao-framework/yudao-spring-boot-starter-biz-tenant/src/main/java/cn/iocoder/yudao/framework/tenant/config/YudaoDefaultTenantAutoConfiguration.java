package cn.iocoder.yudao.framework.tenant.config;

import cn.iocoder.yudao.framework.common.enums.WebFilterOrderEnum;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnoreAspect;
import cn.iocoder.yudao.framework.tenant.core.db.TenantDatabaseInterceptor;
import cn.iocoder.yudao.framework.tenant.core.web.TenantContextWebFilter;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

@AutoConfiguration
@Conditional(YudaoDefaultTenantAutoConfiguration.DefaultTenantScopeCondition.class)
@EnableConfigurationProperties(TenantProperties.class)
public class YudaoDefaultTenantAutoConfiguration {

    @Bean
    public TenantLineInnerInterceptor defaultTenantLineInnerInterceptor(TenantProperties properties,
                                                                         MybatisPlusInterceptor interceptor) {
        TenantLineInnerInterceptor inner = new TenantLineInnerInterceptor(new TenantDatabaseInterceptor(properties));
        MyBatisUtils.addInterceptor(interceptor, inner, 0);
        return inner;
    }

    @Bean
    public FilterRegistrationBean<TenantContextWebFilter> defaultTenantContextWebFilter(TenantProperties properties) {
        FilterRegistrationBean<TenantContextWebFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TenantContextWebFilter(properties));
        registrationBean.setOrder(WebFilterOrderEnum.TENANT_CONTEXT_FILTER);
        return registrationBean;
    }

    @Bean
    public TenantIgnoreAspect tenantIgnoreAspect() {
        return new TenantIgnoreAspect();
    }

    public static class DefaultTenantScopeCondition implements Condition {

        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            String enabled = context.getEnvironment().getProperty("yudao.tenant.enable", "true");
            if (!"false".equalsIgnoreCase(enabled)) {
                return false;
            }

            String defaultTenantId = context.getEnvironment().getProperty("yudao.tenant.default-tenant-id");
            if (!StringUtils.hasText(defaultTenantId)) {
                return false;
            }
            long tenantId;
            try {
                tenantId = Long.parseLong(defaultTenantId.trim());
            } catch (NumberFormatException exception) {
                throw new IllegalStateException("yudao.tenant.default-tenant-id must be a positive integer", exception);
            }
            if (tenantId <= 0) {
                throw new IllegalStateException("yudao.tenant.default-tenant-id must be a positive integer");
            }
            return true;
        }

    }

}
