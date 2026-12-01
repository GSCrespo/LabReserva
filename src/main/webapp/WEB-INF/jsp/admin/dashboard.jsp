<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="titulo" value="Dashboard" scope="request"/>

<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>

<h1>Dashboard de uso</h1>

<%-- F06: Exibe a quantidade de usuarios online --%>
<div class="cartao">
    <h2>Usuários on-line</h2>
    <p>Total: <strong>${usuariosOnline}</strong></p>
</div>

<div class="cartao">
    O painel (ocupação da semana, reservas por status,
    laboratórios mais usados e horário de maior procura)
    será montado pelo <code>DashboardService</code> na etapa D02.
</div>

<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>