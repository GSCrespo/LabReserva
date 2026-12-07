package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class LaboratorioServiceImpl implements LaboratorioService {

    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    public List<Laboratorio> listarTodos(Usuario usuario) {
        Autorizacao.exigirUsuario(usuario);
        return ExecutorBanco.semTransacao(conn -> new LaboratorioDAO(conn).listarTodos());
    }

    @Override
    public List<Laboratorio> listarAtivos(Usuario usuario) {
        List<Laboratorio> ativos = new ArrayList<>();
        for (Laboratorio l : listarTodos(usuario)) {
            if (l.isAtivo()) ativos.add(l);
        }
        return ativos;
    }

    @Override
    public Laboratorio buscarPorId(Usuario usuario, long id) {
        Autorizacao.exigirUsuario(usuario);
        return ExecutorBanco.semTransacao(conn -> new LaboratorioDAO(conn).buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado.")));
    }

    @Override
    public Laboratorio buscarPorCodigo(Usuario usuario, String codigo) {
        Autorizacao.exigirUsuario(usuario);
        String limpo = codigo == null ? "" : codigo.trim().toUpperCase();
        return ExecutorBanco.semTransacao(conn -> new LaboratorioDAO(conn).buscarPorCodigo(limpo)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + limpo + " não encontrado.")));
    }

    @Override
    public Laboratorio cadastrar(Usuario usuario, Laboratorio laboratorio) {
        Autorizacao.exigirAdmin(usuario, "cadastrar laboratórios");
        validar(laboratorio);
        return ExecutorBanco.semTransacao(conn -> {
            try {
                return new LaboratorioDAO(conn).inserir(laboratorio);
            } catch (SQLIntegrityConstraintViolationException e) {
                throw codigoRepetido(laboratorio);
            }
        });
    }

    @Override
    public Laboratorio atualizar(Usuario usuario, Laboratorio laboratorio) {
        Autorizacao.exigirAdmin(usuario, "editar laboratórios");
        if (laboratorio == null || laboratorio.getId() == null) {
            throw new DadosInvalidosException("Laboratório não informado.");
        }
        validar(laboratorio);
        return ExecutorBanco.semTransacao(conn -> {
            try {
                if (!new LaboratorioDAO(conn).atualizar(laboratorio)) {
                    throw new NaoEncontradoException("Laboratório não encontrado.");
                }
                return laboratorio;
            } catch (SQLIntegrityConstraintViolationException e) {
                throw codigoRepetido(laboratorio);
            }
        });
    }

    @Override
    public Laboratorio alternarAtivo(Usuario usuario, long id) {
        Autorizacao.exigirAdmin(usuario, "ativar ou desativar laboratórios");
        return ExecutorBanco.semTransacao(conn -> {
            LaboratorioDAO dao = new LaboratorioDAO(conn);
            Laboratorio lab = dao.buscarPorId(id)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
            lab.setAtivo(!lab.isAtivo());
            dao.atualizar(lab);
            return lab;
        });
    }

    /** Normaliza (código em maiúsculas, textos sem espaços nas pontas) e valida o formato. */
    private void validar(Laboratorio l) {
        if (l != null) {
            if (l.getCodigo() != null) l.setCodigo(l.getCodigo().trim().toUpperCase());
            if (l.getNome() != null) l.setNome(l.getNome().trim());
            if (l.getRecursos() != null) l.setRecursos(l.getRecursos().trim());
        }
        List<String> erros = validator.validar(l);
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(erros);
        }
    }

    private DadosInvalidosException codigoRepetido(Laboratorio l) {
        return new DadosInvalidosException("Já existe um laboratório com o código " + l.getCodigo() + ".");
    }
}
