package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.service.AgendaPublicaService;

import com.google.gson.Gson;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AgendaPublicaComando implements Comando {

    private final AgendaPublicaService service =
            new AgendaPublicaService();

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        String codigo = ctx.parametro("lab");
        String data = ctx.parametro("data");

        if (codigo == null || codigo.isBlank()
                || data == null || data.isBlank()) {

            ctx.responder(400,
                    "{\"erro\":\"Informe o laboratorio e a data\"}");
            return;
        }

        try {

            List<AgendaPublicaDTO> agenda =
                    service.consultarAgenda(
                            codigo, LocalDate.parse(data));

            if (agenda == null) {
                ctx.responder(404,
                        "{\"erro\":\"Laboratorio nao encontrado\"}");
                return;
            }

            Gson gson = new Gson();

            ctx.responder(200, gson.toJson(agenda));

        } catch (DateTimeParseException e) {

            ctx.responder(400,
                    "{\"erro\":\"Data invalida\"}");

        } catch (SQLException e) {

            ctx.responder(500,
                    "{\"erro\":\"Erro ao consultar agenda\"}");
        }
    }
}