package com.st2i.st2isharedrbac.config;

import com.st2i.st2isharedrbac.aspect.RequirePermissionAspect;
import com.st2i.st2isharedrbac.client.RbacClient;
import com.st2i.st2isharedrbac.core.RbacAuthorizationClientService;
import com.st2i.st2isharedrbac.core.RbacAuthorizationClientServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@EnableFeignClients(basePackages = "com.st2i.st2isharedrbac.client")
public class RbacAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RbacAuthorizationClientService rbacAuthorizationClientService(RbacClient rbacClient) {
        return new RbacAuthorizationClientServiceImpl(rbacClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public RequirePermissionAspect requirePermissionAspect(
            RbacAuthorizationClientService rbacAuthorizationClientService
    ) {
        return new RequirePermissionAspect(rbacAuthorizationClientService);
    }

    @Bean
    @ConditionalOnMissingBean
    public RbacFeignAuthInterceptor rbacFeignAuthInterceptor() {
        return new RbacFeignAuthInterceptor();
    }
}