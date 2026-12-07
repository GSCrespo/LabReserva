package br.edu.ifsp.labreserva.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Faixa de horário já ocupada. Futuro HTTP 409. Guarda as datas que falharam (J06). */
public class ConflitoHorarioException extends ErroNegocioException {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final List<LocalDate> datas;

    public ConflitoHorarioException(String mensagem) {
        super(mensagem);
        this.datas = new ArrayList<>();
    }

    public ConflitoHorarioException(List<LocalDate> datas) {
        super("Conflito de horário nas datas: " + formatar(datas) + ". Nenhuma reserva foi criada.");
        this.datas = new ArrayList<>(datas);
    }

    public List<LocalDate> getDatas() { return datas; }

    private static String formatar(List<LocalDate> datas) {
        List<String> txt = new ArrayList<>();
        for (LocalDate d : datas) txt.add(d.format(BR));
        return String.join(", ", txt);
    }
}
