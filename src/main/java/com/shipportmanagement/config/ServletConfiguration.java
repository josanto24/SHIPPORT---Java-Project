package com.shipportmanagement.config;

import com.shipportmanagement.controller.AuthenticationServlet;
import com.shipportmanagement.controller.DashboardServlet;
import com.shipportmanagement.service.AuthenticationService;
import com.shipportmanagement.service.AuthenticationSessionService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.util.EnumSet;

@Configuration
public class ServletConfiguration {

    @Bean
    public ServletRegistrationBean<AuthenticationServlet> authenticationServlet(
            AuthenticationService authenticationService,
            AuthenticationSessionService sessionService) {
        return new ServletRegistrationBean<>(
                new AuthenticationServlet(authenticationService, sessionService),
                "/servlet/auth/*");
    }

    @Bean
    public ServletRegistrationBean<DashboardServlet> dashboardServlet(
            AuthenticationSessionService sessionService) {
        return new ServletRegistrationBean<>(new DashboardServlet(sessionService),
                "/servlet/auth/dashboard", "/dashboard");
    }

    @Bean
    public FilterRegistrationBean<Filter> dashboardHtmlProtectionFilter(
            AuthenticationSessionService sessionService) {
        Filter filter = (ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) -> {
            HttpServletRequest request = (HttpServletRequest) servletRequest;
            HttpServletResponse response = (HttpServletResponse) servletResponse;
            if (request.getSession(false) == null
                    || !sessionService.hasValidRole(request.getSession(false))) {
                response.sendRedirect(request.getContextPath() + "/login.html");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
        };

        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>(filter);
        registration.addUrlPatterns("/dashboard.html");
        registration.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST));
        return registration;
    }

    @Bean
    public FilterRegistrationBean<Filter> privateResponseCacheControlFilter() {
        Filter filter = (ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) -> {
            HttpServletRequest request = (HttpServletRequest) servletRequest;
            HttpServletResponse response = (HttpServletResponse) servletResponse;
            String path = request.getRequestURI().substring(request.getContextPath().length());
            if (path.startsWith("/api/") || path.startsWith("/servlet/auth/")
                    || path.equals("/dashboard") || path.equals("/dashboard.html")
                    || path.equals("/ships.html") || path.equals("/ports.html")
                    || path.equals("/berths.html") || path.equals("/schedules.html")
                    || path.equals("/reports.html") || path.equals("/settings.html")) {
                response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
                response.setHeader("Pragma", "no-cache");
                response.setDateHeader("Expires", 0);
                response.setHeader("Vary", "Cookie");
            }
            chain.doFilter(servletRequest, servletResponse);
        };

        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>(filter);
        registration.addUrlPatterns("/*");
        registration.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST, DispatcherType.FORWARD));
        registration.setOrder(Integer.MIN_VALUE);
        return registration;
    }
}
