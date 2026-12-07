package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Base dos Page Controllers: encaminhamento para a JSP, PRG com mensagem "flash"
 * (exibida uma única vez) e acesso ao usuário da sessão.
 */
public abstract class PaginaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FLASH = "flashMensagem";
    private static final String PASTA_JSP = "/WEB-INF/jsp/";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Provisório: o FiltroEncoding (F01) passa a fazer isso para toda a aplicação.
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        try {
            super.service(req, resp);
        } catch (AcessoNegadoException e) {
            // Perfil sem permissão que escapou do FiltroAutorizacao (F03): página de erro 403.
            if (!resp.isCommitted()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
        }
    }

    /** Forward para uma JSP; move a mensagem flash da sessão para a requisição (some depois de exibida). */
    protected void encaminhar(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws ServletException, IOException {
        HttpSession sessao = req.getSession(false);
        if (sessao != null) {
            Object mensagem = sessao.getAttribute(FLASH);
            if (mensagem != null) {
                req.setAttribute("mensagem", mensagem);
                sessao.removeAttribute(FLASH);
            }
        }
        req.getRequestDispatcher(PASTA_JSP + jsp).forward(req, resp);
    }

    /** Erro de validação: volta ao formulário por FORWARD, com mensagens (os campos vêm de param.*). */
    protected void encaminharComErros(HttpServletRequest req, HttpServletResponse resp, String jsp,
            List<String> erros) throws ServletException, IOException {
        req.setAttribute("erros", erros);
        encaminhar(req, resp, jsp);
    }

    /** Sucesso: guarda a mensagem na sessão e responde com REDIRECT (Post/Redirect/Get). */
    protected void redirecionar(HttpServletRequest req, HttpServletResponse resp, String caminho, String mensagem)
            throws IOException {
        if (mensagem != null) {
            req.getSession().setAttribute(FLASH, mensagem);
        }
        resp.sendRedirect(req.getContextPath() + caminho);
    }

    /**
     * Usuário logado ou, se não houver, redireciona para /login e devolve null.
     * Defesa extra: o FiltroAutenticacao (F02) é quem barra a página antes de chegar aqui.
     */
    protected UsuarioSessao usuarioOuLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UsuarioSessao usuario = UsuarioSessao.de(req);
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
        return usuario;
    }

    protected static Long lerLong(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : Long.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Laboratórios indexados pelo id, para a JSP mostrar o código: ${labs[reserva.laboratorioId].codigo}. */
    protected static Map<Long, Laboratorio> laboratoriosPorId(Connection conn) throws SQLException {
        Map<Long, Laboratorio> mapa = new LinkedHashMap<>();
        for (Laboratorio l : new LaboratorioDAO(conn).listarTodos()) {
            mapa.put(l.getId(), l);
        }
        return mapa;
    }
    
    /** Laboratórios indexados pelo id, para a JSP mostrar o código: ${labs[reserva.laboratorioId].codigo}. */
    protected static Map<Long, Laboratorio> indexarPorId(List<Laboratorio> laboratorios) {
        Map<Long, Laboratorio> mapa = new LinkedHashMap<>();
        for (Laboratorio l : laboratorios) {
            mapa.put(l.getId(), l);
        }
        return mapa;
    }
}
