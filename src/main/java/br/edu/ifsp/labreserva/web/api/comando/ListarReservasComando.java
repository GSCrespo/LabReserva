package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.mapper.ReservaMapper;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.api.ErroApiException;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ListarReservasComando implements Comando {

    private final ReservaService reservaService;
    private final Gson gson = new Gson();

    public ListarReservasComando(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        StatusReserva status = null;
        Long laboratorioId = null;

        if (usuario.paraUsuario().getPerfil() == Perfil.ADMIN) {

            String statusParametro = ctx.parametro("status");
            String labParametro = ctx.parametro("lab");

            try {

                if (statusParametro != null && !statusParametro.isBlank()) {
                    status = StatusReserva.valueOf(
                            statusParametro.toUpperCase());
                }

                if (labParametro != null && !labParametro.isBlank()) {
                    laboratorioId = Long.parseLong(labParametro);

                    if (laboratorioId <= 0) {
                        throw new IllegalArgumentException();
                    }
                }

            } catch (IllegalArgumentException e) {

                throw new ErroApiException(400,
                        "Filtro de status ou laboratório inválido.");
            }
        }

        List<Reserva> reservas = reservaService.listarReservas(
                usuario.paraUsuario(), status, laboratorioId);

        List<ReservaDTO> resposta = new ArrayList<>();

        for (Reserva reserva : reservas) {
            resposta.add(ReservaMapper.paraDTO(reserva));
        }

        ctx.responder(200, gson.toJson(resposta));
    }
}