package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.DashboardDAO;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.listener.SessaoListener;

import java.sql.SQLException;

public class DashboardServiceImpl implements DashboardService {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    public DashboardDTO montar(Usuario usuario) {

        Autorizacao.exigirAdmin(usuario, "consultar o dashboard");

        try {
            DashboardDTO dashboard = new DashboardDTO();

            dashboard.setOcupacaoSemana(
                    dashboardDAO.ocupacaoSemana());

            dashboard.setReservasPorStatus(
                    dashboardDAO.reservasPorStatus());

            dashboard.setLaboratoriosMaisUsados(
                    dashboardDAO.laboratoriosMaisUsados());

            dashboard.setHorarioMaiorProcura(
                    dashboardDAO.horarioMaiorProcura());

            dashboard.setUsuariosOnline(
                    SessaoListener.getUsuariosOnline());

            return dashboard;

        } catch (SQLException e) {
            throw new AplicacaoException(
                    "Erro ao carregar dashboard", e);
        }
    }
}