package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.validator.ReservaValidator;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Regras de reserva (seção 2) e transações (J05, J06, J07).
 *
 * Concorrência: operações que criam ou aprovam reservas começam travando a linha do laboratório
 * (SELECT ... FOR UPDATE), então duas requisições para o mesmo laboratório ficam em fila.
 */
public class ReservaServiceImpl implements ReservaService {

    private static final int ANTECEDENCIA_MAXIMA_DIAS = 30;
    private static final int MAX_FUTURAS_ALUNO = 2;
    private static final int MIN_SEMANAS = 2;
    private static final int MAX_SEMANAS = 8;

    private final ReservaValidator validator = new ReservaValidator();

    // ===================== J05: reserva avulsa =====================

    @Override
    public Reserva reservar(Usuario usuario, Reserva pedido) {
        Autorizacao.exigirUsuario(usuario);
        validarFormato(pedido);

        return ExecutorBanco.emTransacao(conn -> {
            ReservaDAO reservaDao = new ReservaDAO(conn);
            Laboratorio lab = travarLaboratorio(conn, pedido.getLaboratorioId());
            LocalDateTime agora = LocalDateTime.now();
            exigirRegrasDeNegocio(usuario, pedido, lab, agora.toLocalDate());

            if (usuario.getPerfil() == Perfil.ALUNO && reservaDao.contarFuturasAtivas(
                    usuario.getId(), agora.toLocalDate(), agora.toLocalTime()) >= MAX_FUTURAS_ALUNO) {
                throw new RegraNegocioException("O aluno pode ter no máximo " + MAX_FUTURAS_ALUNO
                        + " reservas futuras ativas.");
            }

            if (!reservaDao.buscarAtivasSobrepostasParaAtualizacao(lab.getId(), pedido.getData(),
                    pedido.getHoraInicio(), pedido.getHoraFim(), 0).isEmpty()) {
                throw new ConflitoHorarioException(List.of(pedido.getData()));
            }

            return reservaDao.inserir(montar(usuario, pedido, pedido.getData(), null));
        });
    }

    // ===================== J06: reserva recorrente =====================

    @Override
    public List<Reserva> reservarRecorrente(Usuario usuario, Reserva pedido, int semanas) {
        Autorizacao.exigirProfessorOuAdmin(usuario, "criar reservas recorrentes");

        if (semanas < MIN_SEMANAS || semanas > MAX_SEMANAS) {
            throw new DadosInvalidosException("A recorrência deve ter de " + MIN_SEMANAS + " a "
                    + MAX_SEMANAS + " semanas.");
        }

        validarFormato(pedido);

        return ExecutorBanco.emTransacao(conn -> {
            ReservaDAO reservaDao = new ReservaDAO(conn);
            Laboratorio lab = travarLaboratorio(conn, pedido.getLaboratorioId());

            // Antecedência, duração e capacidade valem para a primeira data; as demais repetem a mesma faixa.
            exigirRegrasDeNegocio(usuario, pedido, lab, LocalDate.now());

            List<LocalDate> datasComConflito = new ArrayList<>();

            for (int i = 0; i < semanas; i++) {
                LocalDate data = pedido.getData().plusWeeks(i);

                if (!reservaDao.buscarAtivasSobrepostasParaAtualizacao(lab.getId(), data,
                        pedido.getHoraInicio(), pedido.getHoraFim(), 0).isEmpty()) {
                    datasComConflito.add(data);
                }
            }

            if (!datasComConflito.isEmpty()) {
                throw new ConflitoHorarioException(datasComConflito);
            }

            String grupo = UUID.randomUUID().toString();
            List<Reserva> criadas = new ArrayList<>();

            for (int i = 0; i < semanas; i++) {
                criadas.add(reservaDao.inserir(montar(usuario, pedido, pedido.getData().plusWeeks(i), grupo)));
            }

            return criadas;
        });
    }

    // ===================== cancelamento =====================

    @Override
    public void cancelar(Usuario usuario, long reservaId) {
        Autorizacao.exigirUsuario(usuario);

        ExecutorBanco.emTransacao(conn -> {
            ReservaDAO dao = new ReservaDAO(conn);

            Reserva reserva = dao.buscarPorIdParaAtualizacao(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

            RuntimeException negado = motivoDeNegacao(usuario, reserva, LocalDateTime.now());

            if (negado != null) {
                throw negado;
            }

            dao.atualizarStatus(reservaId, StatusReserva.CANCELADA);

            return null;
        });
    }

    @Override
    public boolean podeCancelar(Usuario usuario, Reserva reserva) {
        if (usuario == null || usuario.getId() == null || usuario.getPerfil() == null || reserva == null) {
            return false;
        }

        return motivoDeNegacao(usuario, reserva, LocalDateTime.now()) == null;
    }

    /** null = pode cancelar; senão, a exceção que explica o motivo (mesma regra para a tela e para a operação). */
    private RuntimeException motivoDeNegacao(Usuario usuario, Reserva reserva, LocalDateTime agora) {
        boolean admin = usuario.getPerfil() == Perfil.ADMIN;

        if (!admin && usuario.getId() != reserva.getUsuarioId()) {
            return new AcessoNegadoException("Você só pode cancelar as suas reservas.");
        }

        if (!reserva.getStatus().isAtiva()) {
            return new RegraNegocioException("Só é possível cancelar reservas pendentes ou confirmadas.");
        }

        if (admin) {
            return null;
        }

        LocalDateTime inicio = LocalDateTime.of(reserva.getData(), reserva.getHoraInicio());

        if (agora.isAfter(inicio.minusHours(1))) {
            return new RegraNegocioException(
                    "O cancelamento só é permitido até 1 hora antes do início. Procure o administrador.");
        }

        return null;
    }

    // ===================== J07: aprovar / recusar =====================

    @Override
    public Reserva aprovar(Usuario usuario, long reservaId) {
        Autorizacao.exigirAdmin(usuario, "aprovar reservas");

        return ExecutorBanco.emTransacao(conn -> {
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Reserva previa = reservaDao.buscarPorId(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

            travarLaboratorio(conn, previa.getLaboratorioId());

            Reserva reserva = reservaDao.buscarPorIdParaAtualizacao(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Apenas reservas pendentes podem ser aprovadas.");
            }

            boolean conflitaComConfirmada = reservaDao.buscarAtivasSobrepostasParaAtualizacao(
                    reserva.getLaboratorioId(), reserva.getData(), reserva.getHoraInicio(),
                    reserva.getHoraFim(), reservaId)
                    .stream().anyMatch(r -> r.getStatus() == StatusReserva.CONFIRMADA);

            if (conflitaComConfirmada) {
                throw new ConflitoHorarioException(
                        "A reserva passou a conflitar com uma reserva confirmada e não pode ser aprovada.");
            }

            reservaDao.atualizarStatus(reservaId, StatusReserva.CONFIRMADA);
            reserva.setStatus(StatusReserva.CONFIRMADA);

            return reserva;
        });
    }

    @Override
    public Reserva recusar(Usuario usuario, long reservaId) {
        Autorizacao.exigirAdmin(usuario, "recusar reservas");

        return ExecutorBanco.emTransacao(conn -> {
            ReservaDAO dao = new ReservaDAO(conn);

            Reserva reserva = dao.buscarPorIdParaAtualizacao(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Apenas reservas pendentes podem ser recusadas.");
            }

            dao.atualizarStatus(reservaId, StatusReserva.RECUSADA);
            reserva.setStatus(StatusReserva.RECUSADA);

            return reserva;
        });
    }

    // ===================== consultas =====================

    @Override
    public List<Reserva> agenda(Usuario usuario, long laboratorioId, LocalDate de, LocalDate ate) {
        Autorizacao.exigirUsuario(usuario);

        if (de == null || ate == null || de.isAfter(ate)) {
            throw new DadosInvalidosException("Informe um intervalo de datas válido.");
        }

        return ExecutorBanco.semTransacao(conn -> {
            new LaboratorioDAO(conn).buscarPorId(laboratorioId)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));

            return new ReservaDAO(conn).listarAgenda(laboratorioId, de, ate);
        });
    }

    @Override
    public List<Reserva> minhasReservas(Usuario usuario) {
        Autorizacao.exigirUsuario(usuario);

        return ExecutorBanco.semTransacao(conn ->
                new ReservaDAO(conn).listarPorUsuario(usuario.getId()));
    }

    @Override
    public List<Reserva> pendentes(Usuario usuario) {
        Autorizacao.exigirAdmin(usuario, "ver as reservas pendentes");

        return ExecutorBanco.semTransacao(conn ->
                new ReservaDAO(conn).listarPendentes());
    }

    // A01: listagem de reservas pela API

    @Override
    public List<Reserva> listarReservas(Usuario usuario,
            StatusReserva status, Long laboratorioId) {

        Autorizacao.exigirUsuario(usuario);

        return ExecutorBanco.semTransacao(conn -> {
            ReservaDAO dao = new ReservaDAO(conn);

            if (usuario.getPerfil() == Perfil.ADMIN) {
                return dao.listarTodas(status, laboratorioId);
            }

            return dao.listarPorUsuario(usuario.getId());
        });
    }

    @Override
    public Map<Long, String> nomesDosSolicitantes(Usuario usuario, List<Reserva> reservas) {
        Autorizacao.exigirAdmin(usuario, "ver os solicitantes das reservas");

        return ExecutorBanco.semTransacao(conn -> {
            Map<Long, String> nomes = new HashMap<>();
            UsuarioDAO dao = new UsuarioDAO(conn);

            for (Reserva r : reservas) {
                if (!nomes.containsKey(r.getUsuarioId())) {
                    dao.buscarPorId(r.getUsuarioId()).ifPresent(u ->
                            nomes.put(u.getId(), u.getNome()));
                }
            }

            return nomes;
        });
    }

    // ===================== regras da seção 2 =====================

    /** Regras de FORMATO (seção 2): ReservaValidator devolve todas as mensagens de uma vez. */
    private void validarFormato(Reserva pedido) {
        List<String> erros = validator.validar(pedido);

        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(erros);
        }
    }

    /** Regras que dependem do laboratório, do perfil ou do relógio. */
    private void exigirRegrasDeNegocio(Usuario usuario, Reserva p, Laboratorio lab, LocalDate hoje) {
        List<String> erros = new ArrayList<>();

        if (p.getHoraInicio().isBefore(LocalTime.of(7, 0))
                || p.getHoraFim().isAfter(LocalTime.of(23, 0))) {
            erros.add("O horário de funcionamento é das 07:00 às 23:00.");
        }

        if (!lab.isAtivo()) {
            erros.add("Laboratório inativo não recebe reservas.");
        }

        if (p.getParticipantes() > lab.getCapacidade()) {
            erros.add("O número de participantes não pode passar da capacidade do laboratório ("
                    + lab.getCapacidade() + ").");
        }

        long maxHoras = usuario.getPerfil() == Perfil.ALUNO ? 2 : 4;

        if (Duration.between(p.getHoraInicio(), p.getHoraFim()).toHours() > maxHoras) {
            erros.add("Duração máxima de " + maxHoras + " h por reserva.");
        }

        if (!p.getData().isAfter(hoje) || p.getData().isAfter(hoje.plusDays(ANTECEDENCIA_MAXIMA_DIAS))) {
            erros.add("A data deve ser futura e no máximo " + ANTECEDENCIA_MAXIMA_DIAS + " dias à frente.");
        }

        if (!erros.isEmpty()) {
            throw new RegraNegocioException(String.join(" ", erros));
        }
    }

    private Laboratorio travarLaboratorio(Connection conn, long laboratorioId) throws SQLException {
        return new LaboratorioDAO(conn).buscarPorIdParaAtualizacao(laboratorioId)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
    }

    private Reserva montar(Usuario usuario, Reserva base, LocalDate data, String grupo) {
        Reserva r = new Reserva();

        r.setLaboratorioId(base.getLaboratorioId());
        r.setUsuarioId(usuario.getId());
        r.setData(data);
        r.setHoraInicio(base.getHoraInicio());
        r.setHoraFim(base.getHoraFim());
        r.setParticipantes(base.getParticipantes());
        r.setFinalidade(base.getFinalidade().trim());
        r.setStatus(usuario.getPerfil() == Perfil.ALUNO ? StatusReserva.PENDENTE : StatusReserva.CONFIRMADA);
        r.setCriadaEm(LocalDateTime.now().withNano(0));
        r.setGrupoRecorrencia(grupo);

        return r;
    }
}