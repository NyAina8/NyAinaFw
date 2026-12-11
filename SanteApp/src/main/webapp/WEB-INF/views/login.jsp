<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.util.Html" %>
<!doctype html>
<html lang="fr">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Connexion | Santé</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><main class="login-shell"><div class="login-content"><p class="eyebrow">Espace santé</p><h1>Connexion</h1>
<% if (request.getAttribute("error") != null) { %><p class="alert" role="alert"><%= Html.escape(request.getAttribute("error")) %></p><% } %>
<form method="post" action="<%= request.getContextPath() %>/login">
<label for="email">Adresse e-mail</label><input id="email" name="email" type="email" autocomplete="username" required>
<label for="password">Mot de passe</label><input id="password" name="password" type="password" autocomplete="current-password" required>
<button type="submit">Se connecter</button></form></div></main></body></html>
