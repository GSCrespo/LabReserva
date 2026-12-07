package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.DashboardDAO;
import br.edu.ifsp.labreserva.dto.DashboardDTO;

import java.sql.SQLException;

public class DashboardService {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    public DashboardDTO gerarDashboard(int usuariosOnline)
            throws SQLException {

        DashboardDTO dashboard = new DashboardDTO();

        dashboard.setOcupacaoSemana(
                dashboardDAO.ocupacaoSemana());

        dashboard.setReservasPorStatus(
                dashboardDAO.reservasPorStatus());

        dashboard.setLaboratoriosMaisUsados(
                dashboardDAO.laboratoriosMaisUsados());

        dashboard.setHorarioMaiorProcura(
                dashboardDAO.horarioMaiorProcura());

        dashboard.setUsuariosOnline(usuariosOnline);

        return dashboard;
    }
}