package br.edu.ifsp.labreserva.dto;

import java.util.Map;

public class DashboardDTO {

    private Map<String, Double> ocupacaoSemana;
    private Map<String, Integer> reservasPorStatus;
    private Map<String, Integer> laboratoriosMaisUsados;
    private String horarioMaiorProcura;
    private int usuariosOnline;

    public Map<String, Double> getOcupacaoSemana() {
        return ocupacaoSemana;
    }

    public void setOcupacaoSemana(Map<String, Double> ocupacaoSemana) {
        this.ocupacaoSemana = ocupacaoSemana;
    }

    public Map<String, Integer> getReservasPorStatus() {
        return reservasPorStatus;
    }

    public void setReservasPorStatus(Map<String, Integer> reservasPorStatus) {
        this.reservasPorStatus = reservasPorStatus;
    }

    public Map<String, Integer> getLaboratoriosMaisUsados() {
        return laboratoriosMaisUsados;
    }

    public void setLaboratoriosMaisUsados(Map<String, Integer> laboratoriosMaisUsados) {
        this.laboratoriosMaisUsados = laboratoriosMaisUsados;
    }

    public String getHorarioMaiorProcura() {
        return horarioMaiorProcura;
    }

    public void setHorarioMaiorProcura(String horarioMaiorProcura) {
        this.horarioMaiorProcura = horarioMaiorProcura;
    }

    public int getUsuariosOnline() {
        return usuariosOnline;
    }

    public void setUsuariosOnline(int usuariosOnline) {
        this.usuariosOnline = usuariosOnline;
    }
}