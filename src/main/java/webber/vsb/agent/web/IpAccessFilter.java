package webber.vsb.agent.web;

import webber.vsb.agent.config.Config;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class IpAccessFilter implements Filter {

    private static final String LOOPBACK_IPV6 = "0:0:0:0:0:0:0:1";
    private volatile List<String> rules = new ArrayList<String>();

    @Override
    public void init(FilterConfig filterConfig) {
        reloadRules();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        String remoteIp = request.getRemoteAddr();
        if (isAllowed(remoteIp)) {
            chain.doFilter(request, response);
            return;
        }

        if (response instanceof HttpServletResponse) {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
            httpResponse.setCharacterEncoding("UTF-8");
            httpResponse.setContentType("text/plain;charset=UTF-8");
        } else {
            response.setCharacterEncoding("UTF-8");
            response.setContentType("text/plain;charset=UTF-8");
        }

        response.getWriter().write("IP 不允许访问: " + remoteIp + "。请在 config.properties 的 allowed_ips 中添加允许规则。");
    }

    @Override
    public void destroy() {
    }

    private void reloadRules() {
        String raw = Config.getInstance().getAllowedIps();
        List<String> parsed = new ArrayList<String>();
        if (raw != null) {
            String[] parts = raw.split(",");
            for (int i = 0; i < parts.length; i++) {
                String part = parts[i] == null ? "" : parts[i].trim();
                if (!part.isEmpty()) {
                    parsed.add(part);
                }
            }
        }
        if (parsed.isEmpty()) {
            parsed.add("127.0.0.1");
            parsed.add("localhost");
            parsed.add("::1");
        }
        this.rules = parsed;
    }

    private boolean isAllowed(String remoteIp) {
        if (remoteIp == null || remoteIp.trim().isEmpty()) {
            return false;
        }
        String normalizedIp = normalizeIp(remoteIp);
        String latestRaw = Config.getInstance().getAllowedIps();
        if (latestRaw != null && !latestRaw.equals(joinRules(rules))) {
            reloadRules();
        }

        for (int i = 0; i < rules.size(); i++) {
            String rule = rules.get(i);
            if (matchesRule(normalizedIp, rule)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesRule(String ip, String rule) {
        if (rule == null || rule.isEmpty()) {
            return false;
        }
        String normalizedRule = rule.trim();
        if (normalizedRule.equalsIgnoreCase("localhost")) {
            return isLoopback(ip);
        }
        if (normalizedRule.indexOf('*') >= 0) {
            String regex = normalizedRule
                    .replace(".", "\\.")
                    .replace(":", "\\:")
                    .replace("*", ".*");
            return ip.matches(regex);
        }
        return ip.equals(normalizeIp(normalizedRule));
    }

    private boolean isLoopback(String ip) {
        return "127.0.0.1".equals(ip) || "::1".equals(ip) || LOOPBACK_IPV6.equals(ip);
    }

    private String normalizeIp(String ip) {
        if (LOOPBACK_IPV6.equals(ip)) {
            return "::1";
        }
        return ip;
    }

    private String joinRules(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(values.get(i));
        }
        return sb.toString();
    }
}
