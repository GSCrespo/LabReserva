package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.ErroNegocioException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Page Controller de /admin/pendentes: lista as pendentes, aprova ou recusa (PRG). Só traduz entrada e saída. */
@WebServlet("/admin/pendentes")
public class AdminPendentesPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();
    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        listar(req, resp, logado.paraUsuario(), null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        Usuario usuario = logado.paraUsuario();

        Long id = lerLong(req.getParameter("id"));
        if (id == null) {
            listar(req, resp, usuario, List.of("Reserva inválida."));
            return;
        }
        try {
            if ("recusar".equals(req.getParameter("acao"))) {
                reservaService.recusar(usuario, id);
                redirecionar(req, resp, "/admin/pendentes", "Reserva recusada.");
            } else {
                reservaService.aprovar(usuario, id);
                redirecionar(req, resp, "/admin/pendentes", "Reserva aprovada.");         // sucesso: REDIRECT
            }
        } catch (ErroNegocioException e) {
            listar(req, resp, usuario, e.getMensagens());                                  // erro: FORWARD
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp, Usuario usuario, List<String> erros)
            throws ServletException, IOException {
        List<Reserva> pendentes = reservaService.pendentes(usuario);
        req.setAttribute("pendentes", pendentes);
        req.setAttribute("usuarios", reservaService.nomesDosSolicitantes(usuario, pendentes));
        req.setAttribute("labs", indexarPorId(laboratorioService.listarTodos(usuario)));
        if (erros == null) {
            encaminhar(req, resp, "admin/pendentes.jsp");
        } else {
            encaminharComErros(req, resp, "admin/pendentes.jsp", erros);
        }
    }
}
