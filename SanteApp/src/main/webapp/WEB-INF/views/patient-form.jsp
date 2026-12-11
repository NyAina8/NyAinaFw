<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.dto.PatientForm,mg.sante.util.Html" %>
<% PatientForm form = (PatientForm) request.getAttribute("form"); Object id = request.getAttribute("id"); boolean editing = id != null; %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title><%= editing ? "Modifier" : "Ajouter" %> un patient | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/patients">Patients</a></nav></header>
<main class="container narrow"><p class="eyebrow">Patients</p><h1><%= editing ? "Modifier" : "Ajouter" %> un patient</h1>
<% if (request.getAttribute("error") != null) { %><p class="alert" role="alert"><%= Html.escape(request.getAttribute("error")) %></p><% } %>
<form method="post" action="<%= request.getContextPath() %>/patients/<%= editing ? "update" : "create" %>">
<% if (editing) { %><input type="hidden" name="id" value="<%= Html.escape(id) %>"><% } %>
<label for="nom">Nom</label><input id="nom" name="nom" maxlength="120" value="<%= Html.escape(form.getNom()) %>" required>
<label for="email">Adresse e-mail</label><input id="email" name="email" type="email" maxlength="254" value="<%= Html.escape(form.getEmail()) %>" required>
<label for="password">Mot de passe <%= editing ? "(laisser vide pour conserver)" : "" %></label>
<input id="password" name="password" type="password" minlength="12" autocomplete="new-password" <%= editing ? "" : "required" %>>
<div class="form-actions"><button type="submit"><%= editing ? "Enregistrer" : "Créer le patient" %></button>
<a href="<%= request.getContextPath() %>/patients">Annuler</a></div></form></main></body></html>
