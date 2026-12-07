package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import java.util.List;

/** Contrato dos laboratórios. Consultas: qualquer usuário logado. Cadastro, edição e ativação: ADMIN. */
public interface LaboratorioService {

    List<Laboratorio> listarTodos(Usuario usuario);

    List<Laboratorio> listarAtivos(Usuario usuario);

    /** @throws NaoEncontradoException se o id não existe */
    Laboratorio buscarPorId(Usuario usuario, long id);

    /** @throws NaoEncontradoException se o código não existe */
    Laboratorio buscarPorCodigo(Usuario usuario, String codigo);

    /** @throws AcessoNegadoException se não for ADMIN; DadosInvalidosException se inválido ou código repetido */
    Laboratorio cadastrar(Usuario usuario, Laboratorio laboratorio);

    /** @throws NaoEncontradoException se o id não existe */
    Laboratorio atualizar(Usuario usuario, Laboratorio laboratorio);

    /** Ativa o laboratório inativo ou desativa o ativo. */
    Laboratorio alternarAtivo(Usuario usuario, long id);
}
