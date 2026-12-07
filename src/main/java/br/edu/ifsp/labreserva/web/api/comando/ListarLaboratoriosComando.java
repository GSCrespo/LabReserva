package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.mapper.LaboratorioMapper;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.api.ErroApiException;

import com.google.gson.Gson;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ListarLaboratoriosComando implements Comando {

    private final LaboratorioService laboratorioService;
    private final Gson gson = new Gson();

    public ListarLaboratoriosComando(LaboratorioService laboratorioService) {
        this.laboratorioService = laboratorioService;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        ctx.exigirUsuario();

        try {
            List<Laboratorio> laboratorios = laboratorioService.listarTodos();

            List<LaboratorioDTO> resposta = new ArrayList<>();

            for (Laboratorio laboratorio : laboratorios) {
                resposta.add(LaboratorioMapper.paraDTO(laboratorio));
            }

            ctx.responder(200, gson.toJson(resposta));

        } catch (SQLException e) {
            throw new ErroApiException(500, "Erro ao listar laboratórios.");
        }
    }
}