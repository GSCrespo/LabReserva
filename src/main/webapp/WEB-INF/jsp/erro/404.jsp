<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Página não encontrada" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>404 &ndash; Página não encontrada</h1>
<div class="cartao">
  <p>O endereço acessado não existe.</p>
  <p><a class="botao" href="${ctx}/agenda">Voltar para a agenda</a></p>
</div>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
