package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

public class AgendaPublicaService {

    public List<AgendaPublicaDTO> consultarAgenda(
            String codigo, LocalDate data)
            throws SQLException {

        List<AgendaPublicaDTO> resultado = new ArrayList<>();

        LocalDate inicio = data.with(DayOfWeek.MONDAY);
        LocalDate fim = inicio.plusDays(4);

        try (Connection conn = ConnectionFactory.getConnection()) {

            LaboratorioDAO laboratorioDAO = new LaboratorioDAO(conn);
            ReservaDAO reservaDAO = new ReservaDAO(conn);

            Laboratorio laboratorio = laboratorioDAO
                    .buscarPorCodigo(codigo)
                    .orElse(null);

            if (laboratorio == null || !laboratorio.isAtivo()) {
                return null;
            }

            List<Reserva> reservas = reservaDAO.listarAgenda(
                    laboratorio.getId(), inicio, fim);

            for (Reserva reserva : reservas) {

                AgendaPublicaDTO dto = new AgendaPublicaDTO(
                        reserva.getData().toString(),
                        reserva.getHoraInicio().toString(),
                        reserva.getHoraFim().toString()
                );

                resultado.add(dto);
            }
        }

        return resultado;
    }
}