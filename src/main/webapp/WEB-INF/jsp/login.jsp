<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Entrar" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Entrar</h1>
<div class="cartao" style="max-width:420px">
  <form method="post" action="${ctx}/login">
    <label for="email">E-mail</label>
    <input type="email" id="email" name="email" value="<c:out value='${param.email}'/>" autofocus>
    <label for="senha">Senha</label>
    <input type="password" id="senha" name="senha">
    <%-- "Lembrar meu e-mail" (S04) entra aqui na feature/sessao --%>
    <p><button type="submit">Entrar</button></p>
  </form>
</div>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
