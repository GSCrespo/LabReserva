<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Laboratórios" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Laboratórios</h1>

<div class="cartao">
  <h2 style="margin-top:0"><c:out value="${empty form.id ? 'Novo laboratório' : 'Editar laboratório'}"/></h2>
  <form method="post" action="${ctx}/admin/laboratorios">
    <input type="hidden" name="acao" value="salvar">
    <input type="hidden" name="id" value="${form.id}">
    <div class="linha">
      <div>
        <label for="codigo">Código</label>
        <input type="text" id="codigo" name="codigo" maxlength="20" value="<c:out value='${form.codigo}'/>" placeholder="LAB05">
      </div>
      <div style="flex:2">
        <label for="nome">Nome</label>
        <input type="text" id="nome" name="nome" maxlength="100" value="<c:out value='${form.nome}'/>">
      </div>
      <div>
        <label for="capacidade">Capacidade</label>
        <input type="number" id="capacidade" name="capacidade" min="1" value="${form.capacidade > 0 ? form.capacidade : ''}">
      </div>
    </div>
    <label for="recursos">Recursos</label>
    <input type="text" id="recursos" name="recursos" maxlength="255" value="<c:out value='${form.recursos}'/>">
    <label><input type="checkbox" name="ativo" ${form.ativo ? 'checked' : ''}> Ativo (recebe reservas)</label>
    <p>
      <button type="submit">Salvar</button>
      <c:if test="${not empty form.id}"><a class="botao secundario" href="${ctx}/admin/laboratorios">Novo</a></c:if>
    </p>
  </form>
</div>

<table>
  <thead><tr><th>Código</th><th>Nome</th><th>Capacidade</th><th>Recursos</th><th>Situação</th><th>Ações</th></tr></thead>
  <tbody>
    <c:forEach var="l" items="${laboratorios}">
      <tr class="${l.ativo ? '' : 'inativo'}">
        <td><c:out value="${l.codigo}"/></td>
        <td><c:out value="${l.nome}"/></td>
        <td>${l.capacidade}</td>
        <td><c:out value="${l.recursos}"/></td>
        <td>${l.ativo ? 'Ativo' : 'Inativo'}</td>
        <td>
          <a href="${ctx}/admin/laboratorios?editar=${l.id}">Editar</a>
          <form method="post" action="${ctx}/admin/laboratorios" style="display:inline">
            <input type="hidden" name="acao" value="alternar">
            <input type="hidden" name="id" value="${l.id}">
            <button type="submit" class="secundario">${l.ativo ? 'Desativar' : 'Ativar'}</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
