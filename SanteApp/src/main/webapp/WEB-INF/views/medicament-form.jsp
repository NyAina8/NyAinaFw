<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.util.Html" %><% Long id = (Long) request.getAttribute("id"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Médicament | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/medicaments">Médicaments</a></nav></header>
<main class="container narrow"><h1><%= id == null ? "Ajouter un médicament" : "Modifier le médicament" %></h1>
<% if (request.getAttribute("error") != null) { %><p class="alert"><%= Html.escape(request.getAttribute("error")) %></p><% } %>
<form method="post" action="<%= request.getContextPath() %>/medicaments/<%= id == null ? "create" : "update" %>">
<% if (id != null) { %><input type="hidden" name="id" value="<%= id %>"><% } %>
<label for="libelle">Libellé</label><input id="libelle" name="libelle" maxlength="160" required value="<%= Html.escape(request.getAttribute("libelle")) %>">
<div class="form-actions"><button type="submit">Enregistrer</button><a href="<%= request.getContextPath() %>/medicaments">Annuler</a></div></form></main></body></html>
