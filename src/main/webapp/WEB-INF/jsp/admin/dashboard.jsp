<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="titulo" value="Dashboard" scope="request"/>

<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>

<h1>Dashboard de uso</h1>

<div class="cartao">
    <h2>Usuários on-line</h2>

    <p>Total: <strong>${dashboard.usuariosOnline}</strong></p>
</div>

<div class="cartao">
    <h2>Ocupação semanal dos laboratórios</h2>

    <table>
        <tr>
            <th>Laboratório</th>
            <th>Ocupação</th>
        </tr>

        <c:forEach var="item" items="${dashboard.ocupacaoSemana}">
            <tr>
                <td><c:out value="${item.key}"/></td>
                <td>${item.value}%</td>
            </tr>
        </c:forEach>
    </table>
</div>

<div class="cartao">
    <h2>Reservas por status</h2>

    <table>
        <tr>
            <th>Status</th>
            <th>Quantidade</th>
        </tr>

        <c:forEach var="item" items="${dashboard.reservasPorStatus}">
            <tr>
                <td><c:out value="${item.key}"/></td>
                <td>${item.value}</td>
            </tr>
        </c:forEach>
    </table>
</div>

<div class="cartao">
    <h2>Três laboratórios mais utilizados</h2>

    <table>
        <tr>
            <th>Laboratório</th>
            <th>Reservas</th>
        </tr>

        <c:forEach var="item" items="${dashboard.laboratoriosMaisUsados}">
            <tr>
                <td><c:out value="${item.key}"/></td>
                <td>${item.value}</td>
            </tr>
        </c:forEach>
    </table>
</div>

<div class="cartao">
    <h2>Horário de maior procura</h2>

    <p><strong><c:out value="${dashboard.horarioMaiorProcura}"/></strong></p>
</div>

<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>