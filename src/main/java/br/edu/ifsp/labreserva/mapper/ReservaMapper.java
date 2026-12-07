package br.edu.ifsp.labreserva.mapper;

import br.edu.ifsp.labreserva.dto.CriarReservaDTO;
import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.model.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaMapper {

    public static Reserva paraEntidade(CriarReservaDTO dto) {

        Reserva reserva = new Reserva();

        reserva.setLaboratorioId(dto.getLaboratorioId());
        reserva.setData(LocalDate.parse(dto.getData()));
        reserva.setHoraInicio(LocalTime.parse(dto.getHoraInicio()));
        reserva.setHoraFim(LocalTime.parse(dto.getHoraFim()));
        reserva.setParticipantes(dto.getParticipantes());
        reserva.setFinalidade(dto.getFinalidade());

        return reserva;
    }

    public static ReservaDTO paraDTO(Reserva reserva) {

        return new ReservaDTO(
                reserva.getId(),
                reserva.getLaboratorioId(),
                reserva.getUsuarioId(),
                reserva.getData().toString(),
                reserva.getHoraInicio().toString(),
                reserva.getHoraFim().toString(),
                reserva.getParticipantes(),
                reserva.getFinalidade(),
                reserva.getStatus().name(),
                reserva.getCriadaEm().toString(),
                reserva.getGrupoRecorrencia()
        );
    }
}