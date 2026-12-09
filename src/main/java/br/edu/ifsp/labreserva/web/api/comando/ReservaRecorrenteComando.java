package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.dto.CriarReservaDTO;
import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.mapper.ReservaMapper;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.api.ErroApiException;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ReservaRecorrenteComando implements Comando {

    private final ReservaService reservaService;
    private final Gson gson = new Gson();

    public ReservaRecorrenteComando(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        CriarReservaDTO dados;

        try {
            dados = gson.fromJson(
                    ctx.lerCorpo(), CriarReservaDTO.class);
        } catch (JsonSyntaxException e) {
            throw new ErroApiException(400, "JSON inválido.");
        }

        if (dados == null ||
                dados.getLaboratorioId() == null ||
                dados.getData() == null ||
                dados.getHoraInicio() == null ||
                dados.getHoraFim() == null ||
                dados.getParticipantes() == null ||
                dados.getFinalidade() == null ||
                dados.getSemanas() == null) {

            throw new ErroApiException(400,
                    "Preencha todos os campos obrigatórios.");
        }

        Reserva pedido;

        try {
            pedido = ReservaMapper.paraEntidade(dados);
        } catch (DateTimeParseException e) {
            throw new ErroApiException(400,
                    "Formato de data ou horário inválido.");
        }

        List<Reserva> criadas = reservaService.reservarRecorrente(
                usuario.paraUsuario(),
                pedido,
                dados.getSemanas()
        );

        List<ReservaDTO> resposta = new ArrayList<>();

        for (Reserva reserva : criadas) {
            resposta.add(ReservaMapper.paraDTO(reserva));
        }

        ctx.responder(201, gson.toJson(resposta));
    }
}