<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Agenda" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Agenda semanal</h1>

<c:choose>
  <c:when test="${empty labSelecionado}">
    <div class="cartao">Nenhum laboratório cadastrado.</div>
  </c:when>
  <c:otherwise>
    <form method="get" action="${ctx}/agenda" class="cartao">
      <div class="linha">
        <div>
          <label for="lab">Laboratório</label>
          <select id="lab" name="lab">
            <c:forEach var="l" items="${laboratorios}">
              <option value="${l.id}" ${l.id == labSelecionado.id ? 'selected' : ''}>
                <c:out value="${l.codigo} - ${l.nome}"/><c:if test="${not l.ativo}"> (inativo)</c:if>
              </option>
            </c:forEach>
          </select>
        </div>
        <div style="flex:0"><label>&nbsp;</label><button type="submit">Ver agenda</button></div>
      </div>
    </form>

    <div class="nav-semana">
      <a class="botao secundario" href="${ctx}/agenda?lab=${labSelecionado.id}&semana=${semanaAnterior}">&laquo; Semana anterior</a>
      <strong><c:out value="${grade.titulo}"/></strong>
      <a class="botao secundario" href="${ctx}/agenda?lab=${labSelecionado.id}&semana=${proximaSemana}">Próxima semana &raquo;</a>
    </div>

    <table class="grade">
      <thead>
        <tr>
          <th>Horário</th>
          <c:forEach var="cab" items="${grade.cabecalhos}"><th><c:out value="${cab}"/></th></c:forEach>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="linha" items="${grade.linhas}">
          <tr>
            <th><c:out value="${linha.rotulo}"/></th>
            <c:forEach var="c" items="${linha.celulas}">
              <td class="${c.estado}">
                <c:choose>
                  <c:when test="${c.livre and labSelecionado.ativo}">
                    <a href="${ctx}/reservas/nova?lab=${labSelecionado.id}&data=${c.data}&inicio=${c.hora}&fim=${c.hora + 1}">Livre</a>
                  </c:when>
                  <c:when test="${c.livre}">&mdash;</c:when>
                  <c:when test="${c.estado == 'PENDENTE'}">Pendente</c:when>
                  <c:otherwise>Confirmada</c:otherwise>
                </c:choose>
              </td>
            </c:forEach>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
