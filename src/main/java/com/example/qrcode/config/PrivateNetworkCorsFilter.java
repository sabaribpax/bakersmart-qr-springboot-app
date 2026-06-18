package com.example.qrcode.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter to append the 'Access-Control-Allow-Private-Network: true' header.
 * This satisfies modern browser Private Network Access (PNA) security requirements,
 * allowing public HTTPS websites to make requests to local HTTP (localhost) resources.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PrivateNetworkCorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        response.setHeader("Access-Control-Allow-Private-Network", "true");
        chain.doFilter(req, res);
    }
}
