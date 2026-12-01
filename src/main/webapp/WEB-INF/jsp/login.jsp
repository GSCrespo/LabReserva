<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Entrar" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>Entrar</h1>
<div class="cartao" style="max-width:420px">
  <form method="post" action="${ctx}/login">
    <label for="email">E-mail</label>
    <input type="email" id="email" name="email"
       value="<c:out value='${param.email != null ? param.email : emailLembrado}'/>"
       autofocus>
    <label for="senha">Senha</label>
    <input type="password" id="senha" name="senha">
    <%-- S04: opção para lembrar o e-mail do usuário --%>
<label for="lembrarEmail" style="display: flex; align-items: center; gap: 8px;">
    <input type="checkbox"
           id="lembrarEmail"
           name="lembrarEmail"
           value="true"
           ${not empty emailLembrado or param.lembrarEmail eq 'true' ? 'checked' : ''}
           style="width: auto; margin: 0;">
    Lembrar meu e-mail
</label>
    <p><button type="submit">Entrar</button></p>
  </form>
</div>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
