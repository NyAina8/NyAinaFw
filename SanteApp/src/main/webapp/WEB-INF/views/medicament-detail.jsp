<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="mg.sante.model.Medicament,mg.sante.util.Html" %><% Medicament medicament = (Medicament) request.getAttribute("medicament"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Médicament | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/medicaments">Médicaments</a></nav></header>
<main class="container narrow"><p class="eyebrow">Médicament n°<%= medicament.id() %></p><h1><%= Html.escape(medicament.libelle()) %></h1><a class="button-link" href="<%= request.getContextPath() %>/medicaments/edit?id=<%= medicament.id() %>">Modifier</a></main></body></html>
