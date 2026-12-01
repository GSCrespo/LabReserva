<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${empty titulo ? 'LabReserva' : titulo}"/> · LabReserva</title>

  <style>
    :root { --verde:#2e7d32; --verde-escuro:#1b5e20; --cinza:#f4f6f4; --borda:#d5ddd5; }
    * { box-sizing: border-box; }
    body { margin:0; font-family: system-ui, Segoe UI, Arial, sans-serif; background:var(--cinza); color:#1d2b1d; }
    header { background:var(--verde-escuro); color:#fff; padding:.6rem 1.2rem; display:flex; flex-wrap:wrap; gap:1rem; align-items:center; }
    header strong { font-size:1.2rem; margin-right:1rem; }
    header a { color:#e8f5e9; text-decoration:none; padding:.25rem .5rem; border-radius:4px; }
    header a:hover { background:rgba(255,255,255,.15); }
    header .usuario { margin-left:auto; font-size:.9rem; opacity:.9; }
    main { max-width:1000px; margin:1.2rem auto; padding:0 1rem; }
    h1 { font-size:1.5rem; margin:.2rem 0 1rem; color:var(--verde-escuro); }
    .cartao { background:#fff; border:1px solid var(--borda); border-radius:8px; padding:1rem 1.2rem; margin-bottom:1rem; }
    .alerta { border-radius:6px; padding:.7rem 1rem; margin-bottom:1rem; }
    .alerta.ok { background:#e8f5e9; border:1px solid #a5d6a7; }
    .alerta.erro { background:#fdecea; border:1px solid #f5a8a0; }
    .alerta ul { margin:0; padding-left:1.2rem; }
    label { display:block; font-weight:600; margin:.7rem 0 .2rem; }
    input[type=text], input[type=email], input[type=password], input[type=number], input[type=date], select, textarea {
      width:100%; padding:.5rem; border:1px solid var(--borda); border-radius:6px; font:inherit; }
    input[type=checkbox] { margin-right:.4rem; }
    .linha { display:flex; gap:1rem; flex-wrap:wrap; } .linha > div { flex:1; min-width:150px; }
    button, .botao { background:var(--verde); color:#fff; border:0; padding:.55rem 1rem; border-radius:6px; font:inherit; cursor:pointer; text-decoration:none; display:inline-block; }
    button:hover, .botao:hover { background:var(--verde-escuro); }
    .secundario { background:#607d8b; }
    table { width:100%; border-collapse:collapse; background:#fff; }
    th, td { border:1px solid var(--borda); padding:.45rem .6rem; text-align:left; font-size:.92rem; }
    th { background:#e8f0e8; }
    .grade td { text-align:center; height:2.2rem; width:16%; }
    .grade td.LIVRE { background:#f1f8e9; } .grade td.LIVRE a { color:var(--verde-escuro); text-decoration:none; display:block; }
    .grade td.PENDENTE { background:#fff3cd; } .grade td.CONFIRMADA { background:#f8d7da; }
    .selo { padding:.1rem .5rem; border-radius:10px; font-size:.8rem; font-weight:600; }
    .selo.PENDENTE { background:#fff3cd; } .selo.CONFIRMADA { background:#c8e6c9; }
    .selo.RECUSADA, .selo.CANCELADA { background:#e0e0e0; }
    .nav-semana { display:flex; justify-content:space-between; align-items:center; margin:.8rem 0; }
    .inativo { color:#888; }
    footer { text-align:center; color:#667; font-size:.8rem; padding:1.5rem 0; }
  </style>
</head>

<body>
<header>
  <strong>LabReserva</strong>

  <c:if test="${not empty usuarioLogado}">

    <a href="${ctx}/agenda">Agenda</a>
    <a href="${ctx}/reservas/nova">Nova reserva</a>
    <a href="${ctx}/minhas-reservas">Minhas reservas</a>

    <c:if test="${usuarioLogado.admin}">
      <a href="${ctx}/admin/pendentes">Pendentes</a>
      <a href="${ctx}/admin/laboratorios">Laboratórios</a>
      <a href="${ctx}/admin/dashboard">Dashboard</a>
    </c:if>

    <span class="usuario">
      <c:out value="${usuarioLogado.nome}"/> (${usuarioLogado.perfil})
    </span>

    <%-- S02 - Botão para encerrar a sessão do usuário. --%>
    <form action="${ctx}/logout" method="post">
      <button type="submit">Sair</button>
    </form>

  </c:if>
</header>

<main>
  <c:if test="${not empty mensagem}">
    <div class="alerta ok">
      <c:out value="${mensagem}"/>
    </div>
  </c:if>

  <c:if test="${not empty erros}">
    <div class="alerta erro">
      <ul>
        <c:forEach var="e" items="${erros}">
          <li><c:out value="${e}"/></li>
        </c:forEach>
      </ul>
    </div>
  </c:if>