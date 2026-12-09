package br.edu.ifsp.labreserva.web.page;


import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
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
    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();
    private final ReservaService reservaService = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    	UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        Usuario usuario = logado.paraUsuario();

        LocalDate segunda = segundaDaSemana(req.getParameter("semana"));
        List<Laboratorio> laboratorios = laboratorioService.listarTodos(usuario);
        Laboratorio selecionado = escolher(laboratorios, lerLong(req.getParameter("lab")));
        List<Reserva> reservas = selecionado == null ? List.of()
                : reservaService.agenda(usuario, selecionado.getId(), segunda, segunda.plusDays(4));
        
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
