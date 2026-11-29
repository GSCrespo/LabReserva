<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Nova reserva" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Nova reserva</h1>
<div class="cartao">
  <form method="post" action="${ctx}/reservas/nova">
    <label for="lab">Laboratório</label>
    <select id="lab" name="lab">
      <option value="">Selecione...</option>
      <c:forEach var="l" items="${laboratorios}">
        <option value="${l.id}" ${param.lab == l.id ? 'selected' : ''}>
          <c:out value="${l.codigo} - ${l.nome} (até ${l.capacidade} pessoas)"/>
        </option>
      </c:forEach>
    </select>

    <div class="linha">
      <div>
        <label for="data">Data</label>
        <input type="date" id="data" name="data" value="<c:out value='${param.data}'/>">
      </div>
      <div>
        <label for="inicio">Início</label>
        <select id="inicio" name="inicio">
          <option value="">--</option>
          <c:forEach var="h" begin="7" end="22">
            <option value="${h}" ${param.inicio == h ? 'selected' : ''}>${h < 10 ? '0' : ''}${h}:00</option>
          </c:forEach>
        </select>
      </div>
      <div>
        <label for="fim">Fim</label>
        <select id="fim" name="fim">
          <option value="">--</option>
          <c:forEach var="h" begin="8" end="23">
            <option value="${h}" ${param.fim == h ? 'selected' : ''}>${h < 10 ? '0' : ''}${h}:00</option>
          </c:forEach>
        </select>
      </div>
      <div>
        <label for="participantes">Participantes</label>
        <input type="number" id="participantes" name="participantes" min="1" value="<c:out value='${param.participantes}'/>">
      </div>
    </div>

    <label for="finalidade">Finalidade (5 a 200 caracteres)</label>
    <textarea id="finalidade" name="finalidade" rows="3" maxlength="200"><c:out value="${param.finalidade}"/></textarea>

    <c:if test="${usuarioLogado.professorOuAdmin}">
      <div class="linha" style="margin-top:.7rem">
        <div>
          <label><input type="checkbox" name="recorrente" ${param.recorrente == 'on' ? 'checked' : ''}> Repetir toda semana</label>
        </div>
        <div>
          <label for="semanas">Número de semanas (2 a 8)</label>
          <input type="number" id="semanas" name="semanas" min="2" max="8" value="<c:out value='${empty param.semanas ? 4 : param.semanas}'/>">
        </div>
      </div>
    </c:if>

    <p><button type="submit">Reservar</button> <a class="botao secundario" href="${ctx}/agenda">Cancelar</a></p>
  </form>
</div>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
