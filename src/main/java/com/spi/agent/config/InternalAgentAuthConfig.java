package com.spi.agent.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Java 内部 Agent 接口鉴权配置。
 *
 * <p>Python Agent 调用 /internal/agent/** 接口时需要携带 X-Internal-Token。
 * 如果 agent.internal-token 为空，则认为本地开发环境不启用鉴权。</p>
 */
@Configuration
public class InternalAgentAuthConfig implements WebMvcConfigurer {
    /**
     * Python Agent 请求 Java 内部接口时携带的 token 请求头。
     */
    private static final String TOKEN_HEADER = "X-Internal-Token";

    /**
     * 内部接口 token，配置为空时跳过校验。
     */
    @Value("${agent.internal-token:}")
    private String internalToken;

    /**
     * 注册内部接口拦截器，只拦截 /internal/agent/**。
     *
     * @param registry Spring MVC 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            /**
             * 校验 Python Agent 请求头中的内部服务 token。
             *
             * @param request 当前 HTTP 请求
             * @param response 当前 HTTP 响应
             * @param handler 命中的控制器处理器
             * @return true 表示放行，false 表示拒绝请求
             */
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                if (internalToken == null || internalToken.isBlank()) {
                    return true;
                }
                if (internalToken.equals(request.getHeader(TOKEN_HEADER))) {
                    return true;
                }
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        }).addPathPatterns("/internal/agent/**");
    }
}
