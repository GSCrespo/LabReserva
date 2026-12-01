package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class FiltroAutenticacao implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String caminho = req.getServletPath();

        if (caminho.equals("/login")
                || req.getRequestURI().equals(req.getContextPath() + "/api/auth/login")
                || req.getRequestURI().startsWith(req.getContextPath() + "/api/publico/")) {

            chain.doFilter(req, resp);
            return;
        }

        /** Consulta o usuário sem criar uma sessão. */
        UsuarioSessao usuario = UsuarioSessao.de(req);

        if (usuario == null) {

            /** Retorna JSON quando a requisição é da API. */
            if (req.getRequestURI().startsWith(req.getContextPath() + "/api/")) {

                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"erro\":\"Usuário não autenticado.\"}");

            } else {

                //  Página de login.
                resp.sendRedirect(req.getContextPath() + "/login");
            }

            return;
        }

        // Permite o acesso ao usuário que esta autenticado
        chain.doFilter(req, resp);
    }
}