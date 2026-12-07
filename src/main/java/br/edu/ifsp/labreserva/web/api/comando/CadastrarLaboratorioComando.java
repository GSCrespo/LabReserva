package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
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
import java.sql.SQLException;

public class CadastrarLaboratorioComando implements Comando {

    private final LaboratorioService laboratorioService;
    private final Gson gson = new Gson();

    public CadastrarLaboratorioComando(LaboratorioService laboratorioService) {
        this.laboratorioService = laboratorioService;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        if (!usuario.isAdmin()) {
            throw new ErroApiException(403, "Acesso negado.");
        }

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

        try {
            Laboratorio laboratorio = LaboratorioMapper.paraEntidade(dados);

            Laboratorio criado = laboratorioService.cadastrar(laboratorio);

            LaboratorioDTO resposta = LaboratorioMapper.paraDTO(criado);

            ctx.responder(201, gson.toJson(resposta));

        } catch (IllegalArgumentException e) {
            throw new ErroApiException(400, e.getMessage());

        } catch (SQLException e) {
            throw new ErroApiException(500, "Erro ao cadastrar laboratório.");
        }
    }
}