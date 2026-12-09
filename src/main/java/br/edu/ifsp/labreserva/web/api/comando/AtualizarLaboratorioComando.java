package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.mapper.LaboratorioMapper;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.api.ErroApiException;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;

public class AtualizarLaboratorioComando implements Comando {

    private final LaboratorioService laboratorioService;
    private final Gson gson = new Gson();

    public AtualizarLaboratorioComando(LaboratorioService laboratorioService) {
        this.laboratorioService = laboratorioService;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        if (!usuario.isAdmin()) {
            throw new ErroApiException(403, "Acesso negado.");
        }

        long id = ctx.idCaminho("id");

        LaboratorioEntradaDTO dados;

        try {
            dados = gson.fromJson(
                    ctx.lerCorpo(), LaboratorioEntradaDTO.class);

        } catch (JsonSyntaxException e) {
            throw new ErroApiException(400, "JSON inválido.");
        }

        if (dados == null ||
                dados.getCodigo() == null ||
                dados.getCodigo().isBlank() ||
                dados.getNome() == null ||
                dados.getNome().isBlank() ||
                dados.getCapacidade() == null ||
                dados.getCapacidade() <= 0 ||
                dados.getAtivo() == null) {

            throw new ErroApiException(400, "Dados inválidos.");
        }

        Laboratorio laboratorio =
                LaboratorioMapper.paraEntidade(dados);

        laboratorio.setId(id);

        Laboratorio atualizado =
                laboratorioService.atualizar(
                        usuario.paraUsuario(), laboratorio);

        ctx.responder(200,
                gson.toJson(LaboratorioMapper.paraDTO(atualizado)));
    }
}