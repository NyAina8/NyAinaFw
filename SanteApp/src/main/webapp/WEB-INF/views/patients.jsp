<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="java.util.List,mg.sante.model.Utilisateur,mg.sante.util.Html" %>
<% List<Utilisateur> patients = (List<Utilisateur>) request.getAttribute("patients"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Patients | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/home">Accueil</a>
<form method="post" action="<%= request.getContextPath() %>/logout"><button class="text-button" type="submit">Déconnexion</button></form></nav></header>
<main class="container"><div class="page-heading"><div><p class="eyebrow">Gestion</p><h1>Patients</h1></div>
<a class="button-link" href="<%= request.getContextPath() %>/patients/new">Ajouter un patient</a></div>
<div class="table-wrap"><table><thead><tr><th>Nom</th><th>E-mail</th><th>Actions</th></tr></thead><tbody>
<% for (Utilisateur patient : patients) { %><tr><td><%= Html.escape(patient.getNom()) %></td><td><%= Html.escape(patient.getEmail()) %></td>
<td class="actions"><a href="<%= request.getContextPath() %>/patients/detail?id=<%= patient.getId() %>">Détails</a>
<a href="<%= request.getContextPath() %>/patients/edit?id=<%= patient.getId() %>">Modifier</a>
<form method="post" action="<%= request.getContextPath() %>/patients/delete" onsubmit="return confirm('Supprimer ce patient ?')">
<input type="hidden" name="id" value="<%= patient.getId() %>"><button class="danger-link" type="submit">Supprimer</button></form></td></tr><% } %>
</tbody></table><% if (patients.isEmpty()) { %><p class="empty">Aucun patient enregistré.</p><% } %></div></main></body></html>
