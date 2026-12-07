package com.oaknowledgelab.backend.web;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.MDC;

final class TraceIdFilter implements Filter {

    static final String HEADER = "X-Trace-Id";
    static final String MDC_KEY = "traceId";
    private static final String REQUEST_ATTRIBUTE = TraceIdFilter.class.getName() + ".traceId";

    static String forRequest(ServletRequest request) {
        String traceId = (String) request.getAttribute(REQUEST_ATTRIBUTE);
        if (traceId == null) {
            traceId = UUID.randomUUID().toString();
            request.setAttribute(REQUEST_ATTRIBUTE, traceId);
        }
        return traceId;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String traceId = forRequest(request);
        ((HttpServletResponse) response).setHeader(HEADER, traceId);
        String previous = MDC.get(MDC_KEY);
        MDC.put(MDC_KEY, traceId);
        try {
            chain.doFilter(request, response);
        } finally {
            if (previous == null) {
                MDC.remove(MDC_KEY);
            } else {
                MDC.put(MDC_KEY, previous);
            }
        }
    }
}
