package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Contrato das operações de reserva, compartilhado pela web, pela API e pelo importador.
 * Todas recebem o usuário autenticado e aplicam as regras e os perfis da seção 2.
 * Falhas: DadosInvalidosException (400), AcessoNegadoException (403), NaoEncontradoException (404),
 * ConflitoHorarioException (409) e RegraNegocioException (422).
 */
public interface ReservaService {

    /**
     * Cria uma reserva avulsa. O pedido traz laboratorioId, data, horaInicio, horaFim, participantes e
     * finalidade. Aluno: nasce PENDENTE; professor e admin: CONFIRMADA. Conflito e inserção na mesma transação.
     */
    Reserva reservar(Usuario usuario, Reserva pedido);

    /** Professor/admin: a mesma faixa por 2 a 8 semanas, todas ou nenhuma. */
    List<Reserva> reservarRecorrente(Usuario usuario, Reserva pedido, int semanas);

    /** Dono até 1 h antes do início; admin a qualquer momento. */
    void cancelar(Usuario usuario, long reservaId);

    /** Admin: PENDENTE vira CONFIRMADA, depois de verificar os conflitos de novo. */
    Reserva aprovar(Usuario usuario, long reservaId);

    /** Admin: PENDENTE vira RECUSADA. */
    Reserva recusar(Usuario usuario, long reservaId);

    /** Reservas ativas do laboratório entre duas datas, inclusive. */
    List<Reserva> agenda(Usuario usuario, long laboratorioId, LocalDate de, LocalDate ate);

    /** Todas as reservas do usuário, em qualquer status. */
    List<Reserva> minhasReservas(Usuario usuario);

    /** Admin: reservas aguardando aprovação. */
    List<Reserva> pendentes(Usuario usuario);

    /** Admin: nome de quem solicitou cada reserva. */
    Map<Long, String> nomesDosSolicitantes(Usuario usuario, List<Reserva> reservas);

    /** Verifica se a reserva pode ser cancelada pelo usuário. */
    boolean podeCancelar(Usuario usuario, Reserva reserva);

    /** Listagem de reservas com filtros para o administrador. */
    List<Reserva> listarReservas(Usuario usuario,
            StatusReserva status, Long laboratorioId);
}