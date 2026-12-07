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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Page Controller de /minhas-reservas: lista as reservas do usuário e cancela (PRG). Só traduz entrada e saída. */
@WebServlet("/minhas-reservas")
public class MinhasReservasPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();
    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        abrir(req, resp, logado.paraUsuario(), null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        Usuario usuario = logado.paraUsuario();

        Long id = lerLong(req.getParameter("id"));
        if (id == null) {
            abrir(req, resp, usuario, List.of("Reserva inválida."));
            return;
        }
        try {
            reservaService.cancelar(usuario, id);
            redirecionar(req, resp, "/minhas-reservas", "Reserva cancelada.");          // sucesso: REDIRECT
        } catch (ErroNegocioException e) {
            abrir(req, resp, usuario, e.getMensagens());                                 // erro: FORWARD
        }
    }

    private void abrir(HttpServletRequest req, HttpServletResponse resp, Usuario usuario, List<String> erros)
            throws ServletException, IOException {
        List<Reserva> reservas = reservaService.minhasReservas(usuario);
        Set<Long> cancelaveis = new HashSet<>();
        for (Reserva r : reservas) {
            if (reservaService.podeCancelar(usuario, r)) cancelaveis.add(r.getId());     // a regra fica no serviço
        }
        req.setAttribute("reservas", reservas);
        req.setAttribute("cancelaveis", cancelaveis);
        req.setAttribute("labs", indexarPorId(laboratorioService.listarTodos(usuario)));
        if (erros == null) {
            encaminhar(req, resp, "minhas-reservas.jsp");
        } else {
            encaminharComErros(req, resp, "minhas-reservas.jsp", erros);
        }
    }
}
