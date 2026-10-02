package whistledrop.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000;
    private static final int TRACK_LIMIT = 10;   // per minute per client
    private static final int LOGIN_LIMIT = 5;    // per minute per client
    private static final int SUBMIT_LIMIT = 10;  // per minute per client

    private record Window(long start, int count) {}

    // Held in memory only. Never logged or written to the database.
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        int limit = limitFor(request);
        if (limit > 0) {
            String key = request.getRequestURI() + "|" + request.getRemoteAddr();
            if (!allow(key, limit)) {
                response.setStatus(429);
                response.setHeader("Retry-After", "60");
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(
                        "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Too many requests. Try again later.\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private int limitFor(HttpServletRequest request) {
        if (!"POST".equals(request.getMethod())) {
            return 0;
        }
        return switch (request.getRequestURI()) {
            case "/api/reports/track" -> TRACK_LIMIT;
            case "/api/auth/login" -> LOGIN_LIMIT;
            case "/api/reports" -> SUBMIT_LIMIT;
            default -> 0;
        };
    }

    private boolean allow(String key, int limit) {
        long now = System.currentTimeMillis();
        if (windows.size() > 10_000) {
            cleanup(now);
        }
        Window w = windows.compute(key, (k, old) ->
                (old == null || now - old.start() >= WINDOW_MS)
                        ? new Window(now, 1)
                        : new Window(old.start(), old.count() + 1));
        return w.count() <= limit;
    }

    private void cleanup(long now) {
        Iterator<Map.Entry<String, Window>> it = windows.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue().start() >= WINDOW_MS) {
                it.remove();
            }
        }
    }
}