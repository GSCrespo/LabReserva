<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Acesso negado" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>403 &ndash; Acesso negado</h1>
<div class="cartao">
  <p>Você não tem permissão para acessar esta página.</p>
  <p><a class="botao" href="${ctx}/agenda">Voltar para a agenda</a></p>
</div>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
