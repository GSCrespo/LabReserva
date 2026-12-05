package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.ReservaService.Operacao;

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
    private interface Operacao<T> {
        T executar(Connection conn) throws SQLException;
    }

    // ===================== J05: reserva avulsa =====================

    /**
     * Cria uma reserva. A verificação de conflito e a inserção acontecem na mesma transação.
     * O pedido traz laboratorioId, data, horaInicio, horaFim, participantes e finalidade;
     * usuário, status e data de criação são definidos aqui.
     */
    public Reserva reservar(Usuario solicitante, Reserva pedido) {
        return emTransacao(conn -> {
            LaboratorioDAO labDao = new LaboratorioDAO(conn);
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Laboratorio lab = labDao.buscarPorIdParaAtualizacao(pedido.getLaboratorioId())   // trava
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
            LocalDateTime agora = LocalDateTime.now();
            exigirRegras(solicitante, pedido, lab, agora.toLocalDate());

            if (solicitante.getPerfil() == Perfil.ALUNO && reservaDao.contarFuturasAtivas(
                    solicitante.getId(), agora.toLocalDate(), agora.toLocalTime()) >= MAX_FUTURAS_ALUNO) {
                throw new RegraNegocioException("O aluno pode ter no máximo " + MAX_FUTURAS_ALUNO
                        + " reservas futuras ativas.");
            }

            if (!reservaDao.buscarAtivasSobrepostasParaAtualizacao(lab.getId(), pedido.getData(),
                    pedido.getHoraInicio(), pedido.getHoraFim(), 0).isEmpty()) {
                throw new ConflitoHorarioException(List.of(pedido.getData()));
            }

            return reservaDao.inserir(montar(solicitante, pedido, pedido.getData(), null));
        });
    }
    
    /** Cria a mesma faixa toda semana, por 2 a 8 semanas: todas as ocorrências ou nenhuma. */
    public List<Reserva> reservarRecorrente(Usuario solicitante, Reserva pedido, int semanas) {
        if (solicitante.getPerfil() == Perfil.ALUNO) {
            throw new AcessoNegadoException("Apenas professor ou administrador pode criar reservas recorrentes.");
        }
        if (semanas < MIN_SEMANAS || semanas > MAX_SEMANAS) {
            throw new RegraNegocioException("A recorrência deve ter de " + MIN_SEMANAS + " a " + MAX_SEMANAS + " semanas.");
        }
        return emTransacao(conn -> {
            LaboratorioDAO labDao = new LaboratorioDAO(conn);
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Laboratorio lab = labDao.buscarPorIdParaAtualizacao(pedido.getLaboratorioId())   // trava
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
            // As regras de data/hora/duração valem para a primeira ocorrência; as demais repetem a mesma faixa.
            exigirRegras(solicitante, pedido, lab, LocalDate.now());

            List<LocalDate> datasComConflito = new ArrayList<>();
            for (int i = 0; i < semanas; i++) {
                LocalDate data = pedido.getData().plusWeeks(i);
                if (!reservaDao.buscarAtivasSobrepostasParaAtualizacao(lab.getId(), data,
                        pedido.getHoraInicio(), pedido.getHoraFim(), 0).isEmpty()) {
                    datasComConflito.add(data);
                }
            }
            if (!datasComConflito.isEmpty()) {
                throw new ConflitoHorarioException(datasComConflito);   // rollback: nada é gravado
            }

            String grupo = UUID.randomUUID().toString();
            List<Reserva> criadas = new ArrayList<>();
            for (int i = 0; i < semanas; i++) {
                criadas.add(reservaDao.inserir(montar(solicitante, pedido, pedido.getData().plusWeeks(i), grupo)));
            }
            return criadas;
        });
    }
    
    /** Aprova uma reserva pendente, verificando os conflitos de novo na mesma transação. */
    public Reserva aprovar(Usuario solicitante, long reservaId) {
        if (solicitante.getPerfil() != Perfil.ADMIN) {
            throw new AcessoNegadoException("Apenas o administrador pode aprovar reservas.");
        }
        return emTransacao(conn -> {
            LaboratorioDAO labDao = new LaboratorioDAO(conn);
            ReservaDAO reservaDao = new ReservaDAO(conn);

            Reserva previa = reservaDao.buscarPorId(reservaId)
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));
            labDao.buscarPorIdParaAtualizacao(previa.getLaboratorioId());                    // trava o laboratório
            Reserva reserva = reservaDao.buscarPorIdParaAtualizacao(reservaId)                // relê já com a trava
                    .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada."));

            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Apenas reservas pendentes podem ser aprovadas.");
            }
            boolean conflitaComConfirmada = reservaDao.buscarAtivasSobrepostasParaAtualizacao(
                    reserva.getLaboratorioId(), reserva.getData(), reserva.getHoraInicio(),
                    reserva.getHoraFim(), reservaId)
                    .stream().anyMatch(r -> r.getStatus() == StatusReserva.CONFIRMADA);
            if (conflitaComConfirmada) {
                throw new ConflitoHorarioException("A reserva passou a conflitar com uma reserva confirmada e não pode ser aprovada.");
            }

            reservaDao.atualizarStatus(reservaId, StatusReserva.CONFIRMADA);
            reserva.setStatus(StatusReserva.CONFIRMADA);
            return reserva;
        });
    }

    // ===================== regras da seção 2 =====================

    private void exigirRegras(Usuario solicitante, Reserva p, Laboratorio lab, LocalDate hoje) {
        List<String> erros = new ArrayList<>();

        if (!lab.isAtivo()) erros.add("Laboratório inativo não recebe reservas.");
        if (p.getFinalidade() == null || p.getFinalidade().trim().length() < 5 || p.getFinalidade().trim().length() > 200) {
            erros.add("A finalidade deve ter de 5 a 200 caracteres.");
        }
        if (p.getParticipantes() < 1 || p.getParticipantes() > lab.getCapacidade()) {
            erros.add("O número de participantes deve ser de 1 a " + lab.getCapacidade() + ".");
        }

        LocalTime ini = p.getHoraInicio(), fim = p.getHoraFim();
        if (ini == null || fim == null) {
            erros.add("Horário de início e de fim são obrigatórios.");
        } else {
            if (ini.getMinute() != 0 || ini.getSecond() != 0 || fim.getMinute() != 0 || fim.getSecond() != 0) {
                erros.add("Início e fim devem ser em horas cheias.");
            }
            if (!fim.isAfter(ini)) erros.add("O fim deve ser depois do início.");
            if (ini.isBefore(ABERTURA) || fim.isAfter(FECHAMENTO)) erros.add("Funcionamento das 07:00 às 23:00.");
            long maxHoras = solicitante.getPerfil() == Perfil.ALUNO ? 2 : 4;
            if (fim.isAfter(ini) && Duration.between(ini, fim).toHours() > maxHoras) {
                erros.add("Duração máxima de " + maxHoras + " h por reserva.");
            }
        }

        LocalDate data = p.getData();
        if (data == null) {
            erros.add("A data é obrigatória.");
        } else {
            if (data.getDayOfWeek() == DayOfWeek.SATURDAY || data.getDayOfWeek() == DayOfWeek.SUNDAY) {
                erros.add("Funcionamento de segunda a sexta.");
            }
            if (!data.isAfter(hoje) || data.isAfter(hoje.plusDays(ANTECEDENCIA_MAXIMA_DIAS))) {
                erros.add("A data deve ser futura e no máximo " + ANTECEDENCIA_MAXIMA_DIAS + " dias à frente.");
            }
        }

        if (!erros.isEmpty()) throw new RegraNegocioException(String.join(" ", erros));
    }

    private Reserva montar(Usuario solicitante, Reserva base, LocalDate data, String grupo) {
        Reserva r = new Reserva();
        r.setLaboratorioId(base.getLaboratorioId());
        r.setUsuarioId(solicitante.getId());
        r.setData(data);
        r.setHoraInicio(base.getHoraInicio());
        r.setHoraFim(base.getHoraFim());
        r.setParticipantes(base.getParticipantes());
        r.setFinalidade(base.getFinalidade().trim());
        r.setStatus(solicitante.getPerfil() == Perfil.ALUNO ? StatusReserva.PENDENTE : StatusReserva.CONFIRMADA);
        r.setCriadaEm(LocalDateTime.now().withNano(0));
        r.setGrupoRecorrencia(grupo);
        return r;
    }

    // ===================== infraestrutura de transação =====================

    private <T> T emTransacao(Operacao<T> operacao) {
        try (Connection conn = ConnectionFactory.getConnection()) {   // close() devolve ao pool (N03)
            try {
                conn.setAutoCommit(false);
                T resultado = operacao.executar(conn);
                conn.commit();
                return resultado;
            } catch (SQLException e) {
                reverter(conn);
                throw new AplicacaoException("Erro ao acessar o banco de dados.", e);
            } catch (RuntimeException e) {
                reverter(conn);
                throw e;
            } finally {
                restaurarAutoCommit(conn);   // a conexão volta ao pool no modo padrão
            }
        } catch (SQLException e) {
            throw new AplicacaoException("Erro ao acessar o banco de dados.", e);
        }
    }

    private void restaurarAutoCommit(Connection conn) {
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignorada) {
            // se a conexão estiver quebrada, o pool a descarta
        }
    }

    private void reverter(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignorada) {
            // a conexão será fechada de qualquer forma
        }
    }
}
