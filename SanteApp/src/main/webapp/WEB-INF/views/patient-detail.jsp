<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.model.Utilisateur,mg.sante.util.Html" %>
<% Utilisateur patient = (Utilisateur) request.getAttribute("patient"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Patient | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/patients">Patients</a></nav></header>
<main class="container narrow"><p class="eyebrow">Fiche patient</p><h1><%= Html.escape(patient.getNom()) %></h1>
<section class="section"><dl class="details"><div><dt>Nom</dt><dd><%= Html.escape(patient.getNom()) %></dd></div>
<div><dt>E-mail</dt><dd><%= Html.escape(patient.getEmail()) %></dd></div></dl></section>
<section class="section"><h2>Code QR</h2>
<% if (Boolean.TRUE.equals(request.getAttribute("qrReady"))) { %>
<img class="patient-qr" src="<%= request.getAttribute("qrCdnUrl") == null
        ? request.getContextPath() + "/patients/qrcode?id=" + patient.getId()
        : Html.escape(request.getAttribute("qrCdnUrl")) %>" alt="Code QR du patient <%= patient.getId() %>" width="180" height="180">
<% } else { %>
<p>Code QR en attente de generation.</p>
<% if (request.getAttribute("queueError") != null) { %><p class="alert" role="alert">Patient enregistre, mais RabbitMQ est indisponible. Relancez la demande quand il sera actif.</p><% } %>
<form method="post" action="<%= request.getContextPath() %>/patients/qr/request"><input type="hidden" name="id" value="<%= patient.getId() %>"><button type="submit">Demander le QR</button></form>
<% } %></section>
<section class="section"><div class="page-heading"><h2>Consultations</h2><a class="button-link" href="<%= request.getContextPath() %>/consultations/new?patientId=<%= patient.getId() %>">Nouvelle consultation</a></div>
<div id="consultations" data-patient-id="<%= patient.getId() %>" data-base="<%= request.getContextPath() %>"><p>Chargement des consultations…</p></div></section>
<script src="<%= request.getContextPath() %>/assets/consultations.js" defer></script>
<div class="form-actions"><a class="button-link" href="<%= request.getContextPath() %>/patients/edit?id=<%= patient.getId() %>">Modifier</a>
<a href="<%= request.getContextPath() %>/patients">Retour à la liste</a></div></main></body></html>
