<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="java.util.List,mg.sante.model.Medicament,mg.sante.util.Html" %>
<% List<Medicament> medicaments = (List<Medicament>) request.getAttribute("medicaments"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Médicaments | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/patients">Patients</a></nav></header>
<main class="container"><div class="page-heading"><h1>Médicaments</h1><a class="button-link" href="<%= request.getContextPath() %>/medicaments/new">Ajouter</a></div>
<% if (request.getAttribute("error") != null) { %><p class="alert"><%= Html.escape(request.getAttribute("error")) %></p><% } %>
<div class="table-wrap"><table><thead><tr><th>Libellé</th><th>Actions</th></tr></thead><tbody>
<% for (Medicament m : medicaments) { %><tr><td><%= Html.escape(m.libelle()) %></td><td class="actions"><a href="<%= request.getContextPath() %>/medicaments/detail?id=<%= m.id() %>">Détails</a><a href="<%= request.getContextPath() %>/medicaments/edit?id=<%= m.id() %>">Modifier</a><form method="post" action="<%= request.getContextPath() %>/medicaments/delete" onsubmit="return confirm('Supprimer ce médicament ?')"><input type="hidden" name="id" value="<%= m.id() %>"><button class="danger-link" type="submit">Supprimer</button></form></td></tr><% } %>
</tbody></table></div><% if (medicaments.isEmpty()) { %><p class="empty">Aucun médicament enregistré.</p><% } %></main></body></html>
