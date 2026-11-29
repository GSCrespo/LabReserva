package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Reserva;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modelo de apresentação da grade semanal (dias x horas) montado pelo AgendaPage.
 * A JSP só percorre as linhas e células com JSTL; nenhuma regra fica na visão.
 */
public class GradeAgenda {

    public static final int PRIMEIRA_HORA = 7;
    public static final int ULTIMA_HORA = 22;   // a faixa 22:00-23:00 é a última

    public static class Celula {
        private final LocalDate data;
        private final int hora;
        private final String estado;   // LIVRE, PENDENTE ou CONFIRMADA

        Celula(LocalDate data, int hora, String estado) {
            this.data = data;
            this.hora = hora;
            this.estado = estado;
        }

        public LocalDate getData() { return data; }
        public int getHora() { return hora; }
        public String getEstado() { return estado; }
        public boolean isLivre() { return "LIVRE".equals(estado); }
    }

    public static class Linha {
        private final int hora;
        private final List<Celula> celulas = new ArrayList<>();

        Linha(int hora) { this.hora = hora; }

        public int getHora() { return hora; }
        public String getRotulo() { return String.format("%02d:00", hora); }
        public List<Celula> getCelulas() { return celulas; }
    }

    private final List<String> cabecalhos = new ArrayList<>();
    private final List<Linha> linhas = new ArrayList<>();
    private final String titulo;

    public GradeAgenda(LocalDate segunda, List<Reserva> reservas) {
        DateTimeFormatter dia = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("pt-BR"));
        DateTimeFormatter completo = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        List<LocalDate> dias = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            dias.add(segunda.plusDays(i));
            cabecalhos.add(segunda.plusDays(i).format(dia));
        }
        this.titulo = segunda.format(completo) + " a " + segunda.plusDays(4).format(completo);

        for (int hora = PRIMEIRA_HORA; hora <= ULTIMA_HORA; hora++) {
            Linha linha = new Linha(hora);
            for (LocalDate d : dias) {
                linha.celulas.add(new Celula(d, hora, estado(reservas, d, hora)));
            }
            linhas.add(linha);
        }
    }

    /** A faixa [hora, hora+1) está ocupada se alguma reserva ativa cobre essa hora. */
    private String estado(List<Reserva> reservas, LocalDate data, int hora) {
        for (Reserva r : reservas) {
            if (r.getData().equals(data) && r.getHoraInicio().getHour() <= hora && hora < r.getHoraFim().getHour()) {
                return r.getStatus().name();
            }
        }
        return "LIVRE";
    }

    public List<String> getCabecalhos() { return cabecalhos; }
    public List<Linha> getLinhas() { return linhas; }
    public String getTitulo() { return titulo; }
}
