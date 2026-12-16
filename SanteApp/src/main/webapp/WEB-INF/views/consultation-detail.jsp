<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.model.*,mg.sante.util.Html" %>
<% ConsultationDetails details = (ConsultationDetails) request.getAttribute("details"); ConsultationMere c = details.consultation(); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Consultation | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/patients/detail?id=<%= c.patientId() %>">Fiche patient</a></nav></header>
<main class="container narrow"><p class="eyebrow">Consultation n°<%= c.id() %></p><h1><%= Html.escape(c.patientNom()) %></h1>
<section class="section"><dl class="details"><div><dt>Date</dt><dd><%= Html.escape(c.dateHeure()) %></dd></div><div><dt>Médecin</dt><dd><%= Html.escape(c.medecinNom()) %></dd></div><div><dt>Établissement</dt><dd><%= Html.escape(c.etablissementNom()) %></dd></div></dl></section>
<section class="section"><h2>Paramètres</h2><dl class="details"><% for (ConsultationFille p : details.parametres()) { %><div><dt><%= Html.escape(p.libelle()) %></dt><dd><%= Html.escape(p.valeur()) %> <%= Html.escape(p.unite()) %></dd></div><% } %></dl></section>
<section class="section"><h2>Ordonnance</h2><div class="table-wrap"><table><thead><tr><th>Médicament</th><th>Posologie</th><th>Jours</th></tr></thead><tbody><% for (OrdonnanceFille line : details.lignes()) { %><tr><td><%= Html.escape(line.medicament()) %></td><td><%= Html.escape(line.posologie()) %></td><td><%= line.nbJours() %></td></tr><% } %></tbody></table></div></section>
<p><a href="<%= request.getContextPath() %>/patients/detail?id=<%= c.patientId() %>">Retour à la fiche patient</a></p></main></body></html>
