package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.ConflitoHorarioException;
import br.edu.ifsp.labreserva.service.NaoEncontradoException;
import br.edu.ifsp.labreserva.service.RegraNegocioException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Page Controller de /admin/pendentes: lista as pendentes e aprova (J07). Recusar entra com L01. */
@WebServlet("/admin/pendentes")
public class AdminPendentesPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuarioOuLogin(req, resp) == null) return;
        listar(req, resp, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao usuario = usuarioOuLogin(req, resp);
        if (usuario == null) return;

        Long id = lerLong(req.getParameter("id"));
        if (id == null) {
            listar(req, resp, List.of("Reserva inválida."));
            return;
        }
        try {
            reservaService.aprovar(usuario.paraUsuario(), id);
            redirecionar(req, resp, "/admin/pendentes", "Reserva aprovada.");           // sucesso: REDIRECT
        } catch (ConflitoHorarioException | RegraNegocioException | AcessoNegadoException
                | NaoEncontradoException e) {
            listar(req, resp, List.of(e.getMessage()));                                  // erro: FORWARD
        } catch (AplicacaoException e) {
            throw new ServletException(e);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp, List<String> erros)
            throws ServletException, IOException {
        // TODO (L01, feature/service-layer): trocar o acesso direto aos DAOs pelo serviço "pendentes".
        try (Connection conn = ConnectionFactory.getConnection()) {
            List<Reserva> pendentes = new ReservaDAO(conn).listarPendentes();
            Map<Long, Usuario> usuarios = new HashMap<>();
            UsuarioDAO usuarioDao = new UsuarioDAO(conn);
            for (Reserva r : pendentes) {
                if (!usuarios.containsKey(r.getUsuarioId())) {
                    usuarioDao.buscarPorId(r.getUsuarioId()).ifPresent(u -> usuarios.put(u.getId(), u));
                }
            }
            req.setAttribute("pendentes", pendentes);
            req.setAttribute("usuarios", usuarios);
            req.setAttribute("labs", laboratoriosPorId(conn));
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar as reservas pendentes.", e);
        }
        if (erros == null) {
            encaminhar(req, resp, "admin/pendentes.jsp");
        } else {
            encaminharComErros(req, resp, "admin/pendentes.jsp", erros);
        }
    }
}
