package com.audition.configuration;

import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ResponseHeaderInjector extends OncePerRequestFilter {

    private final Tracer tracer;

    public ResponseHeaderInjector(final Tracer tracer) {
        super();
        this.tracer = tracer;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response,
        final FilterChain filterChain)
        throws IOException, ServletException {

        final TraceContext context = tracer.currentSpan() != null ? tracer.currentSpan().context() : null;
        if (context != null) {
            response.setHeader("X-Trace-Id", context.traceId());
            response.setHeader("X-Span-Id", context.spanId());
        }
        filterChain.doFilter(request, response);
    }
}
