package nz.ac.canterbury.seng302.homehelper.authentication;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.Set;

/**
 * This class is a filter that checks if a user is logged in and redirects them to the main page if they are.
 */
public class LoggedInFilter extends GenericFilterBean {

    private final Set<String> restrictedPaths = Set.of("/login", "/register", "/home");

    /**
     * This method checks if a user is logged in and redirects them to the main page if they are.
     * @param request The request object
     * @param response The response object
     * @param chain The filter chain
     * @throws IOException If an IO exception occurs
     * @throws ServletException If a servlet exception occurs
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if (SecurityContextHolder.getContext().getAuthentication() != null &&
                SecurityContextHolder.getContext().getAuthentication().isAuthenticated() &&
                restrictedPaths.contains(httpRequest.getRequestURI())) {
            httpResponse.sendRedirect("/main");
            return;
        }

        chain.doFilter(request, response);
    }
}
