package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Reserva;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Valida o FORMATO de uma reserva (seção 2: horário de funcionamento, horas cheias,
 * participantes e finalidade). Devolve todas as mensagens de uma vez; lista vazia = válida.
 * Regras que dependem de estado (conflito, capacidade do laboratório, antecedência,
 * limites por perfil) ficam no ReservaService.
 */
public class ReservaValidator {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(23, 0);
    private static final int FINALIDADE_MIN = 5;
    private static final int FINALIDADE_MAX = 200;

    public List<String> validar(Reserva r) {
        List<String> erros = new ArrayList<>();
        if (r == null) {
            erros.add("Dados da reserva não informados.");
            return erros;
        }

        if (r.getLaboratorioId() <= 0) {
            erros.add("Selecione um laboratório.");
        }

        if (r.getData() == null) {
            erros.add("Informe a data da reserva.");
        } else if (r.getData().getDayOfWeek() == DayOfWeek.SATURDAY
                || r.getData().getDayOfWeek() == DayOfWeek.SUNDAY) {
            erros.add("O laboratório funciona de segunda a sexta.");
        }

        LocalTime inicio = r.getHoraInicio();
        LocalTime fim = r.getHoraFim();
        if (inicio == null) erros.add("Informe o horário de início.");
        if (fim == null) erros.add("Informe o horário de fim.");
        if (inicio != null && fim != null) {
            if (inicio.getMinute() != 0 || inicio.getSecond() != 0 || fim.getMinute() != 0 || fim.getSecond() != 0) {
                erros.add("Início e fim devem ser em horas cheias (ex.: 08:00).");
            }
            if (!fim.isAfter(inicio)) {
                erros.add("O horário de fim deve ser depois do início.");
            }
            if (inicio.isBefore(ABERTURA) || fim.isAfter(FECHAMENTO)) {
                erros.add("O horário de funcionamento é das 07:00 às 23:00.");
            }
        }

        if (r.getParticipantes() < 1) {
            erros.add("O número de participantes deve ser de pelo menos 1.");
        }

        String finalidade = r.getFinalidade() == null ? "" : r.getFinalidade().trim();
        if (finalidade.isEmpty()) {
            erros.add("Informe a finalidade da reserva.");
        } else if (finalidade.length() < FINALIDADE_MIN || finalidade.length() > FINALIDADE_MAX) {
            erros.add("A finalidade deve ter de " + FINALIDADE_MIN + " a " + FINALIDADE_MAX + " caracteres.");
        }
        return erros;
    }
}
