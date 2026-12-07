package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.ConflitoHorarioException;
import br.edu.ifsp.labreserva.service.NaoEncontradoException;
import br.edu.ifsp.labreserva.service.RegraNegocioException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.validator.ReservaValidator;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Page Controller de /reservas/nova: formulário com Validator + PRG (avulsa e recorrente). */
@WebServlet("/reservas/nova")
public class NovaReservaPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaValidator validator = new ReservaValidator();
    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuarioOuLogin(req, resp) == null) return;
        abrirFormulario(req, resp, null);   // campos opcionais pré-preenchidos por param.* (link da agenda)
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao usuario = usuarioOuLogin(req, resp);
        if (usuario == null) return;

        List<String> erros = new ArrayList<>();
        Reserva pedido = lerPedido(req, erros);
        boolean recorrente = "on".equals(req.getParameter("recorrente"));
        int semanas = 0;
        if (recorrente) {
            try {
                semanas = Integer.parseInt(req.getParameter("semanas").trim());
            } catch (RuntimeException e) {
                erros.add("Informe o número de semanas da recorrência (de 2 a 8).");
            }
        }
        if (erros.isEmpty()) {
            erros.addAll(validator.validar(pedido));       // todas as mensagens de uma vez
        }
        if (!erros.isEmpty()) {
            abrirFormulario(req, resp, erros);             // erro de validação: FORWARD
            return;
        }

        try {
            String mensagem;
            if (recorrente) {
                List<Reserva> criadas = reservaService.reservarRecorrente(usuario.paraUsuario(), pedido, semanas);
                mensagem = criadas.size() + " reservas recorrentes criadas.";
            } else {
                Reserva criada = reservaService.reservar(usuario.paraUsuario(), pedido);
                mensagem = criada.getStatus() == StatusReserva.PENDENTE
                        ? "Reserva solicitada. Ela aguarda a aprovação do administrador."
                        : "Reserva confirmada.";
            }
            redirecionar(req, resp, "/minhas-reservas", mensagem);   // sucesso: REDIRECT
        } catch (ConflitoHorarioException | RegraNegocioException | AcessoNegadoException
                | NaoEncontradoException e) {
            abrirFormulario(req, resp, List.of(e.getMessage()));
        } catch (AplicacaoException e) {
            throw new ServletException(e);                 // falha de infraestrutura: página 500
        }
    }

    /** Converte os parâmetros em Reserva; problemas de conversão viram mensagens em "erros". */
    private Reserva lerPedido(HttpServletRequest req, List<String> erros) {
        Reserva r = new Reserva();

        Long lab = lerLong(req.getParameter("lab"));
        if (lab == null) erros.add("Selecione um laboratório."); else r.setLaboratorioId(lab);

        try {
            r.setData(LocalDate.parse(req.getParameter("data")));
        } catch (RuntimeException e) {
            erros.add("Informe uma data válida.");
        }

        LocalTime inicio = lerHora(req.getParameter("inicio"));
        if (inicio == null) erros.add("Selecione o horário de início."); else r.setHoraInicio(inicio);
        LocalTime fim = lerHora(req.getParameter("fim"));
        if (fim == null) erros.add("Selecione o horário de fim."); else r.setHoraFim(fim);

        try {
            r.setParticipantes(Integer.parseInt(req.getParameter("participantes").trim()));
        } catch (RuntimeException e) {
            erros.add("Informe um número válido de participantes.");
        }

        r.setFinalidade(req.getParameter("finalidade"));
        return r;
    }

    private LocalTime lerHora(String texto) {
        try {
            int hora = Integer.parseInt(texto.trim());
            return hora >= 0 && hora <= 23 ? LocalTime.of(hora, 0) : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void abrirFormulario(HttpServletRequest req, HttpServletResponse resp, List<String> erros)
            throws ServletException, IOException {
        List<Laboratorio> ativos = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection()) {
            for (Laboratorio l : new LaboratorioDAO(conn).listarTodos()) {
                if (l.isAtivo()) ativos.add(l);
            }
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar os laboratórios.", e);
        }
        req.setAttribute("laboratorios", ativos);
        if (erros == null) {
            encaminhar(req, resp, "reserva-form.jsp");
        } else {
            encaminharComErros(req, resp, "reserva-form.jsp", erros);
        }
    }
}
