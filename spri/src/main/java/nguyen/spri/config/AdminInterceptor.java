package nguyen.spri.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import nguyen.spri.entity.User;

/**
 * Protects {@code /admin/**} routes by requiring an authenticated session with the ADMIN role.
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Object sessionObj = (session != null) ? session.getAttribute("user") : null;

        if (!(sessionObj instanceof User currentUser)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/home?forbidden=true");
            return false;
        }

        return true;
    }
}
