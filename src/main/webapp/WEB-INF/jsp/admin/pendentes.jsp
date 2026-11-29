<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Reservas pendentes" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Reservas pendentes</h1>
<c:choose>
  <c:when test="${empty pendentes}">
    <div class="cartao">Nenhuma reserva aguardando aprovação.</div>
  </c:when>
  <c:otherwise>
    <table>
      <thead>
        <tr><th>Solicitante</th><th>Laboratório</th><th>Data</th><th>Horário</th><th>Part.</th><th>Finalidade</th><th>Ação</th></tr>
      </thead>
      <tbody>
        <c:forEach var="r" items="${pendentes}">
          <tr>
            <td><c:out value="${usuarios[r.usuarioId].nome}"/></td>
            <td><c:out value="${labs[r.laboratorioId].codigo}"/></td>
            <td>${r.data}</td>
            <td>${r.horaInicio} - ${r.horaFim}</td>
            <td>${r.participantes}</td>
            <td><c:out value="${r.finalidade}"/></td>
            <td>
              <form method="post" action="${ctx}/admin/pendentes" style="display:inline">
                <input type="hidden" name="id" value="${r.id}">
                <button type="submit">Aprovar</button>
              </form>
              <%-- "Recusar" entra com o serviço de recusa (L01) --%>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
