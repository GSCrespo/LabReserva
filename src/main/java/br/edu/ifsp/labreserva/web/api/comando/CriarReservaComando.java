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

public class CriarReservaComando implements Comando {

    private final ReservaService reservaService;
    private final Gson gson = new Gson();

    public CriarReservaComando(ReservaService reservaService) {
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
                dados.getFinalidade() == null) {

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

        Reserva criada = reservaService.reservar(
                usuario.paraUsuario(), pedido);

        ReservaDTO resposta = ReservaMapper.paraDTO(criada);

        ctx.responder(201, gson.toJson(resposta));
    }
}