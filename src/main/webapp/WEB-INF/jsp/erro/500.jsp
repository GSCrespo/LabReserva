<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Erro interno" scope="request"/>
<c:import url="/WEB-INF/jsp/fragmentos/cabecalho.jsp"/>
<h1>500 &ndash; Erro interno</h1>
<div class="cartao">
  <p>Algo deu errado do nosso lado. Tente novamente em instantes.</p>
  <p><a class="botao" href="${ctx}/agenda">Voltar para a agenda</a></p>
</div>
<c:import url="/WEB-INF/jsp/fragmentos/rodape.jsp"/>
