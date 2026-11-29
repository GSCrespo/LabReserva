<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Minhas reservas" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Minhas reservas</h1>
<c:choose>
  <c:when test="${empty reservas}">
    <div class="cartao">Você ainda não tem reservas. <a href="${ctx}/reservas/nova">Faça a primeira.</a></div>
  </c:when>
  <c:otherwise>
    <table>
      <thead>
        <tr><th>Data</th><th>Horário</th><th>Laboratório</th><th>Participantes</th><th>Finalidade</th><th>Status</th></tr>
      </thead>
      <tbody>
        <c:forEach var="r" items="${reservas}">
          <tr>
            <td>${r.data}</td>
            <td>${r.horaInicio} - ${r.horaFim}</td>
            <td><c:out value="${labs[r.laboratorioId].codigo}"/></td>
            <td>${r.participantes}</td>
            <td><c:out value="${r.finalidade}"/><c:if test="${not empty r.grupoRecorrencia}"> <small>(recorrente)</small></c:if></td>
            <td><span class="selo ${r.status}">${r.status}</span></td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <%-- Botão "cancelar" (quando permitido) entra com o serviço de cancelamento (L01) --%>
  </c:otherwise>
</c:choose>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
