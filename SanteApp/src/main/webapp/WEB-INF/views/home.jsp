<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.model.Utilisateur,mg.sante.util.Html" %>
<% Utilisateur user = (Utilisateur) request.getAttribute("user"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Accueil | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a>
<nav><% if ("medecin".equals(user.getRole())) { %><a href="<%= request.getContextPath() %>/patients">Patients</a><% } %>
<form method="post" action="<%= request.getContextPath() %>/logout"><button class="text-button" type="submit">Déconnexion</button></form></nav></header>
<main class="container"><p class="eyebrow">Mon espace</p><h1>Bonjour, <%= Html.escape(user.getNom()) %></h1>
<section class="section"><h2>Mes informations</h2><dl class="details"><div><dt>Nom</dt><dd><%= Html.escape(user.getNom()) %></dd></div>
<div><dt>E-mail</dt><dd><%= Html.escape(user.getEmail()) %></dd></div></dl></section>
<% if ("medecin".equals(user.getRole())) { %><p class="form-actions"><a class="button-link" href="<%= request.getContextPath() %>/patients">Gérer les patients</a><a class="button-link" href="<%= request.getContextPath() %>/consultations/new">Nouvelle consultation</a><a class="button-link" href="<%= request.getContextPath() %>/medicaments">Médicaments</a></p><% } %>
</main></body></html>
