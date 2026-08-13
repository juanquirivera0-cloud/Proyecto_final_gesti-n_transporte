package com.transporte.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class AuthFilter implements Filter {

    private static final String LOGIN_PAGE = "/login.xhtml";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        boolean esLogin = uri.endsWith(LOGIN_PAGE);
        boolean esRecurso = uri.contains("/javax.faces.resource/");

        HttpSession session = req.getSession(false);
        boolean autenticado = session != null && session.getAttribute("usuario") != null;

        if (esLogin || esRecurso || autenticado) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + LOGIN_PAGE);
        }
    }

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void destroy() { }
}
