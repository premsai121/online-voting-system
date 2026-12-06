package com.voting.filter;

import com.voting.model.User;
import com.voting.util.WebUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Role-based access control.
 * /admin/* is for ADMIN users only, /voter/* is for VOTER users only.
 * Anyone without a session is sent to the login page.
 */
@WebFilter(urlPatterns = {"/admin/*", "/voter/*"})
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        User user = WebUtil.currentUser(req);
        String path = req.getServletPath();

        if (user == null) {
            if (path.startsWith("/admin/api/")) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                WebUtil.flash(req, "error", "Please log in to continue.");
                res.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        boolean adminArea = path.startsWith("/admin/");
        if (adminArea && !user.isAdmin()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Admins only");
            return;
        }
        if (!adminArea && user.isAdmin()) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        // Protected pages must not be cached, so "Back" after logout shows nothing
        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        chain.doFilter(req, res);
    }
}
