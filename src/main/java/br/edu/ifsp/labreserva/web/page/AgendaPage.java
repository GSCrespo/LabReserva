package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import jakarta.servlet.http.Cookie;

/** Page Controller de /agenda: grade da semana de um laboratório, com navegação entre semanas. */
@WebServlet("/agenda")
public class AgendaPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuarioOuLogin(req, resp) == null) return;

        LocalDate segunda = segundaDaSemana(req.getParameter("semana"));
        List<Laboratorio> laboratorios;
        Laboratorio selecionado = null;
        List<Reserva> reservas = List.of();

        // TODO (L01, feature/service-layer): trocar o acesso direto aos DAOs por um serviço de agenda.
        try (Connection conn = ConnectionFactory.getConnection()) {
            laboratorios = new LaboratorioDAO(conn).listarTodos();
         // S05: recupera o laboratório informado na URL.
            Long idLaboratorio = lerLong(req.getParameter("lab"));

            // Caso não seja informado, procura o último laboratório no cookie.
            if (idLaboratorio == null) {
                Cookie[] cookies = req.getCookies();

                if (cookies != null) {
                    for (Cookie cookie : cookies) {
                        if ("ultimoLaboratorio".equals(cookie.getName())) {
                            idLaboratorio = lerLong(cookie.getValue());
                            break;
                        }
                    }
                }
            }

            selecionado = escolher(laboratorios, idLaboratorio);
            
            if (selecionado != null) {
                reservas = new ReservaDAO(conn).listarAgenda(selecionado.getId(), segunda, segunda.plusDays(4));
            }
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar a agenda.", e);
        }

        req.setAttribute("laboratorios", laboratorios);
        if (selecionado != null) {
        	
        	// S05: salva o último laboratório consultado.
        	Cookie cookie = new Cookie(
        	        "ultimoLaboratorio",
        	        selecionado.getId().toString()
        	);

        	cookie.setMaxAge(30 * 24 * 60 * 60);
        	cookie.setHttpOnly(true);
        	cookie.setPath(req.getContextPath());
        	cookie.setSecure(req.isSecure());

        	resp.addCookie(cookie);
        	
            req.setAttribute("labSelecionado", selecionado);
            req.setAttribute("grade", new GradeAgenda(segunda, reservas));
            req.setAttribute("semanaAnterior", segunda.minusWeeks(1));
            req.setAttribute("proximaSemana", segunda.plusWeeks(1));
        }
        encaminhar(req, resp, "agenda.jsp");
    }

    private Laboratorio escolher(List<Laboratorio> labs, Long id) {
        if (id != null) {
            for (Laboratorio l : labs) if (l.getId().equals(id)) return l;
        }
        for (Laboratorio l : labs) if (l.isAtivo()) return l;     // padrão: primeiro laboratório ativo
        return labs.isEmpty() ? null : labs.get(0);
    }

    private LocalDate segundaDaSemana(String texto) {
        LocalDate base;
        try {
            base = texto == null || texto.isBlank() ? null : LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            base = null;
        }
        if (base == null) {
            base = LocalDate.now();
            if (base.getDayOfWeek() == DayOfWeek.SATURDAY || base.getDayOfWeek() == DayOfWeek.SUNDAY) {
                return base.with(TemporalAdjusters.next(DayOfWeek.MONDAY));   // fim de semana: mostra a próxima
            }
        }
        return base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
