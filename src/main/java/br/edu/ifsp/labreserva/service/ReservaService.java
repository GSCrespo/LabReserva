package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservaService {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(23, 0);
    private static final int ANTECEDENCIA_MAXIMA_DIAS = 30;
    private static final int MAX_FUTURAS_ALUNO = 2;
    private static final int MIN_SEMANAS = 2;
    private static final int MAX_SEMANAS = 8;

    @FunctionalInterface
    public interface Operacao<T> {
        T executar(Connection conn) throws SQLException;
    }

    public Reserva reservar(Usuario solicitante, Reserva pedido) {

        return emTransacao(conn -> {

            LaboratorioDAO labDao = new LaboratorioDAO(conn);
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Laboratorio lab = labDao.buscarPorIdParaAtualizacao(
                    pedido.getLaboratorioId())
                    .orElseThrow(() -> new NaoEncontradoException(
                            "Laboratório não encontrado."));

            LocalDateTime agora = LocalDateTime.now();

            exigirRegras(solicitante, pedido, lab, agora.toLocalDate());

            if (solicitante.getPerfil() == Perfil.ALUNO
                    && reservaDao.contarFuturasAtivas(
                            solicitante.getId(),
                            agora.toLocalDate(),
                            agora.toLocalTime()) >= MAX_FUTURAS_ALUNO) {

                throw new RegraNegocioException(
                        "O aluno pode ter no máximo "
                        + MAX_FUTURAS_ALUNO
                        + " reservas futuras ativas.");
            }

            if (!reservaDao.buscarAtivasSobrepostasParaAtualizacao(
                    lab.getId(),
                    pedido.getData(),
                    pedido.getHoraInicio(),
                    pedido.getHoraFim(), 0).isEmpty()) {

                throw new ConflitoHorarioException(
                        List.of(pedido.getData()));
            }

            return reservaDao.inserir(
                    montar(solicitante, pedido, pedido.getData(), null));
        });
    }

    public List<Reserva> reservarRecorrente(
            Usuario solicitante, Reserva pedido, int semanas) {

        if (solicitante.getPerfil() == Perfil.ALUNO) {

            throw new AcessoNegadoException(
                    "Apenas professor ou administrador pode criar reservas recorrentes.");
        }

        if (semanas < MIN_SEMANAS || semanas > MAX_SEMANAS) {

            throw new RegraNegocioException(
                    "A recorrência deve ter de "
                    + MIN_SEMANAS + " a " + MAX_SEMANAS + " semanas.");
        }

        return emTransacao(conn -> {

            LaboratorioDAO labDao = new LaboratorioDAO(conn);
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Laboratorio lab = labDao.buscarPorIdParaAtualizacao(
                    pedido.getLaboratorioId())
                    .orElseThrow(() -> new NaoEncontradoException(
                            "Laboratório não encontrado."));

            exigirRegras(solicitante, pedido, lab, LocalDate.now());

            List<LocalDate> datasComConflito = new ArrayList<>();

            for (int i = 0; i < semanas; i++) {

                LocalDate data = pedido.getData().plusWeeks(i);

                if (!reservaDao.buscarAtivasSobrepostasParaAtualizacao(
                        lab.getId(),
                        data,
                        pedido.getHoraInicio(),
                        pedido.getHoraFim(), 0).isEmpty()) {

                    datasComConflito.add(data);
                }
            }

            if (!datasComConflito.isEmpty()) {

                throw new ConflitoHorarioException(datasComConflito);
            }

            String grupo = UUID.randomUUID().toString();

            List<Reserva> criadas = new ArrayList<>();

            for (int i = 0; i < semanas; i++) {

                criadas.add(reservaDao.inserir(
                        montar(solicitante, pedido,
                                pedido.getData().plusWeeks(i), grupo)));
            }

            return criadas;
        });
    }

    public Reserva aprovar(Usuario solicitante, long reservaId) {

        if (solicitante.getPerfil() != Perfil.ADMIN) {

            throw new AcessoNegadoException(
                    "Apenas o administrador pode aprovar reservas.");
        }

        return emTransacao(conn -> {

            LaboratorioDAO labDao = new LaboratorioDAO(conn);
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Reserva previa = reservaDao.buscarPorId(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException(
                            "Reserva não encontrada."));

            labDao.buscarPorIdParaAtualizacao(previa.getLaboratorioId());

            Reserva reserva = reservaDao.buscarPorIdParaAtualizacao(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException(
                            "Reserva não encontrada."));

            if (reserva.getStatus() != StatusReserva.PENDENTE) {

                throw new RegraNegocioException(
                        "Apenas reservas pendentes podem ser aprovadas.");
            }

            boolean conflitaComConfirmada =
                    reservaDao.buscarAtivasSobrepostasParaAtualizacao(
                            reserva.getLaboratorioId(),
                            reserva.getData(),
                            reserva.getHoraInicio(),
                            reserva.getHoraFim(),
                            reservaId)
                            .stream()
                            .anyMatch(r -> r.getStatus()
                                    == StatusReserva.CONFIRMADA);

            if (conflitaComConfirmada) {

                throw new ConflitoHorarioException(
                        "A reserva passou a conflitar com uma reserva confirmada e não pode ser aprovada.");
            }

            reservaDao.atualizarStatus(
                    reservaId, StatusReserva.CONFIRMADA);

            reserva.setStatus(StatusReserva.CONFIRMADA);

            return reserva;
        });
    }

    public List<Reserva> listarReservas(Usuario solicitante,
            StatusReserva status, Long laboratorioId) {

        return emTransacao(conn -> {

            ReservaDAO reservaDao = new ReservaDAO(conn);

            if (solicitante.getPerfil() == Perfil.ADMIN) {

                return reservaDao.listarTodas(status, laboratorioId);
            }

            return reservaDao.listarPorUsuario(solicitante.getId());
        });
    }

    public void cancelar(Usuario solicitante, long reservaId) {

        emTransacao(conn -> {

            ReservaDAO reservaDao = new ReservaDAO(conn);

            Reserva reserva = reservaDao.buscarPorIdParaAtualizacao(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException(
                            "Reserva não encontrada."));

            boolean admin = solicitante.getPerfil() == Perfil.ADMIN;

            if (!admin && reserva.getUsuarioId() != solicitante.getId()) {

                throw new AcessoNegadoException(
                        "Você não pode cancelar reservas de outros usuários.");
            }

            if (!reserva.getStatus().isAtiva()) {

                throw new RegraNegocioException(
                        "Apenas reservas ativas podem ser canceladas.");
            }

            LocalDateTime inicio = LocalDateTime.of(
                    reserva.getData(), reserva.getHoraInicio());

            if (!admin && LocalDateTime.now().isAfter(inicio.minusHours(1))) {

                throw new RegraNegocioException(
                        "O cancelamento deve ocorrer com pelo menos uma hora de antecedência.");
            }

            reservaDao.atualizarStatus(
                    reservaId, StatusReserva.CANCELADA);

            return null;
        });
    }

    public void recusar(Usuario solicitante, long reservaId) {

        if (solicitante.getPerfil() != Perfil.ADMIN) {

            throw new AcessoNegadoException(
                    "Apenas o administrador pode recusar reservas.");
        }

        emTransacao(conn -> {

            ReservaDAO reservaDao = new ReservaDAO(conn);

            Reserva reserva = reservaDao.buscarPorIdParaAtualizacao(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException(
                            "Reserva não encontrada."));

            if (reserva.getStatus() != StatusReserva.PENDENTE) {

                throw new RegraNegocioException(
                        "Apenas reservas pendentes podem ser recusadas.");
            }

            reservaDao.atualizarStatus(
                    reservaId, StatusReserva.RECUSADA);

            return null;
        });
    }

    private void exigirRegras(Usuario solicitante, Reserva p,
            Laboratorio lab, LocalDate hoje) {

        List<String> erros = new ArrayList<>();

        if (!lab.isAtivo()) {

            erros.add("Laboratório inativo não recebe reservas.");
        }

        if (p.getFinalidade() == null
                || p.getFinalidade().trim().length() < 5
                || p.getFinalidade().trim().length() > 200) {

            erros.add("A finalidade deve ter de 5 a 200 caracteres.");
        }

        if (p.getParticipantes() < 1
                || p.getParticipantes() > lab.getCapacidade()) {

            erros.add("O número de participantes deve ser de 1 a "
                    + lab.getCapacidade() + ".");
        }

        LocalTime ini = p.getHoraInicio();
        LocalTime fim = p.getHoraFim();

        if (ini == null || fim == null) {

            erros.add("Horário de início e de fim são obrigatórios.");

        } else {

            if (ini.getMinute() != 0 || ini.getSecond() != 0
                    || fim.getMinute() != 0 || fim.getSecond() != 0) {

                erros.add("Início e fim devem ser em horas cheias.");
            }

            if (!fim.isAfter(ini)) {

                erros.add("O fim deve ser depois do início.");
            }

            if (ini.isBefore(ABERTURA) || fim.isAfter(FECHAMENTO)) {

                erros.add("Funcionamento das 07:00 às 23:00.");
            }

            long maxHoras = solicitante.getPerfil() == Perfil.ALUNO
                    ? 2 : 4;

            if (fim.isAfter(ini)
                    && Duration.between(ini, fim).toHours() > maxHoras) {

                erros.add("Duração máxima de "
                        + maxHoras + " h por reserva.");
            }
        }

        LocalDate data = p.getData();

        if (data == null) {

            erros.add("A data é obrigatória.");

        } else {

            if (data.getDayOfWeek() == DayOfWeek.SATURDAY
                    || data.getDayOfWeek() == DayOfWeek.SUNDAY) {

                erros.add("Funcionamento de segunda a sexta.");
            }

            if (!data.isAfter(hoje)
                    || data.isAfter(
                            hoje.plusDays(ANTECEDENCIA_MAXIMA_DIAS))) {

                erros.add("A data deve ser futura e no máximo "
                        + ANTECEDENCIA_MAXIMA_DIAS + " dias à frente.");
            }
        }

        if (!erros.isEmpty()) {

            throw new RegraNegocioException(String.join(" ", erros));
        }
    }

    private Reserva montar(Usuario solicitante, Reserva base,
            LocalDate data, String grupo) {

        Reserva r = new Reserva();

        r.setLaboratorioId(base.getLaboratorioId());
        r.setUsuarioId(solicitante.getId());
        r.setData(data);
        r.setHoraInicio(base.getHoraInicio());
        r.setHoraFim(base.getHoraFim());
        r.setParticipantes(base.getParticipantes());
        r.setFinalidade(base.getFinalidade().trim());

        r.setStatus(solicitante.getPerfil() == Perfil.ALUNO
                ? StatusReserva.PENDENTE
                : StatusReserva.CONFIRMADA);

        r.setCriadaEm(LocalDateTime.now().withNano(0));
        r.setGrupoRecorrencia(grupo);

        return r;
    }

    private <T> T emTransacao(Operacao<T> operacao) {

        try (Connection conn = ConnectionFactory.getConnection()) {

            try {

                conn.setAutoCommit(false);

                T resultado = operacao.executar(conn);

                conn.commit();

                return resultado;

            } catch (SQLException e) {

                reverter(conn);

                throw new AplicacaoException(
                        "Erro ao acessar o banco de dados.", e);

            } catch (RuntimeException e) {

                reverter(conn);

                throw e;

            } finally {

                restaurarAutoCommit(conn);
            }

        } catch (SQLException e) {

            throw new AplicacaoException(
                    "Erro ao acessar o banco de dados.", e);
        }
    }

    private void restaurarAutoCommit(Connection conn) {

        try {

            conn.setAutoCommit(true);

        } catch (SQLException ignorada) {

            // Se a conexão estiver quebrada, o pool a descarta.
        }
    }

    private void reverter(Connection conn) {

        try {

            conn.rollback();

        } catch (SQLException ignorada) {

            // A conexão será fechada de qualquer forma.
        }
    }
}