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

public class FiltroAutorizacao implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String caminho = req.getRequestURI()
                .substring(req.getContextPath().length());

        String metodo = req.getMethod();

        // Identifica as paginas administrativas.
        boolean paginaAdmin = caminho.startsWith("/admin/");

        // Identifica as rotas administrativas da API.
        boolean apiAdmin =
                caminho.equals("/api/dashboard")
                || (caminho.equals("/api/laboratorios")
                    && metodo.equals("POST"))
                || (caminho.matches("/api/laboratorios/[^/]+")
                    && metodo.equals("PUT"))
                || (caminho.matches("/api/reservas/[^/]+/(aprovar|recusar)")
                    && metodo.equals("PATCH"));

        if (paginaAdmin || apiAdmin) {

            UsuarioSessao usuario = UsuarioSessao.de(req);

            // Verifica se o usuario possui perfil ADMIN.
            if (usuario == null || !usuario.isAdmin()) {

                if (apiAdmin) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write(
                            "{\"erro\":\"Acesso negado.\"}");
                } else {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                }

                return;
            }
        }

        // Continua a requisicao quando o acesso esta sendo permitido.
        chain.doFilter(request, response);
    }
}