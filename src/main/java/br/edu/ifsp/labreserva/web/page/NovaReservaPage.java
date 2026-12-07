package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Controller de /reservas/nova: converte o formulário em Reserva e chama o serviço (PRG).
 * A validação de formato e as regras de negócio ficam no serviço (L02).
 */
@WebServlet("/reservas/nova")
public class NovaReservaPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final ReservaService reservaService = new ReservaServiceImpl();
    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        abrirFormulario(req, resp, logado.paraUsuario(), null);   // campos pré-preenchidos por param.* (link da agenda)
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        Usuario usuario = logado.paraUsuario();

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
        if (!erros.isEmpty()) {
            abrirFormulario(req, resp, usuario, erros);            // texto que não virou número/data: FORWARD
            return;
        }

        try {
            String mensagem;
            if (recorrente) {
                List<Reserva> criadas = reservaService.reservarRecorrente(usuario, pedido, semanas);
                mensagem = criadas.size() + " reservas recorrentes criadas.";
            } else {
                Reserva criada = reservaService.reservar(usuario, pedido);
                mensagem = criada.getStatus() == StatusReserva.PENDENTE
                        ? "Reserva solicitada. Ela aguarda a aprovação do administrador."
                        : "Reserva confirmada.";
            }
            redirecionar(req, resp, "/minhas-reservas", mensagem);   // sucesso: REDIRECT
        } catch (ErroNegocioException e) {
            abrirFormulario(req, resp, usuario, e.getMensagens());   // dados inválidos, regra, conflito: FORWARD
        }
    }

    /** Converte os parâmetros em Reserva; texto que não vira número, data ou hora gera mensagem em "erros". */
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

    private void abrirFormulario(HttpServletRequest req, HttpServletResponse resp, Usuario usuario,
            List<String> erros) throws ServletException, IOException {
        req.setAttribute("laboratorios", laboratorioService.listarAtivos(usuario));
        if (erros == null) {
            encaminhar(req, resp, "reserva-form.jsp");
        } else {
            encaminharComErros(req, resp, "reserva-form.jsp", erros);
        }
    }
}
