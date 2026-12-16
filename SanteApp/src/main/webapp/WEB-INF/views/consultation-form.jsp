<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="java.util.List,mg.sante.model.Utilisateur,mg.sante.model.Etablissement,mg.sante.model.Parametre,mg.sante.model.Medicament,mg.sante.util.Html" %>
<% List<Utilisateur> patients = (List<Utilisateur>) request.getAttribute("patients");
   List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
   List<Parametre> parametres = (List<Parametre>) request.getAttribute("parametres");
   List<Medicament> medicaments = (List<Medicament>) request.getAttribute("medicaments");
   Long selectedPatient = (Long) request.getAttribute("patientId"); %>
<!doctype html><html lang="fr"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Nouvelle consultation | Santé</title><link rel="stylesheet" href="<%= request.getContextPath() %>/assets/sante.css"></head>
<body><header class="topbar"><a class="brand" href="<%= request.getContextPath() %>/home">Santé</a><nav><a href="<%= request.getContextPath() %>/patients">Patients</a><a href="<%= request.getContextPath() %>/medicaments">Médicaments</a></nav></header>
<main class="container narrow"><p class="eyebrow">Consultation</p><h1>Nouvelle consultation</h1>
<% if (request.getAttribute("error") != null) { %><p class="alert" role="alert"><%= Html.escape(request.getAttribute("error")) %></p><% } %>
<% if (medicaments.isEmpty()) { %><p>Ajoutez d'abord un <a href="<%= request.getContextPath() %>/medicaments/new">médicament</a> pour remplir l'ordonnance.</p><% } %>
<form method="post" action="<%= request.getContextPath() %>/consultations/create">
<label for="patientId">Patient</label><select id="patientId" name="patientId" required><option value="">Choisir</option>
<% for (Utilisateur p : patients) { %><option value="<%= p.getId() %>" <%= selectedPatient != null && selectedPatient == p.getId() ? "selected" : "" %>><%= Html.escape(p.getNom()) %> — <%= Html.escape(p.getEmail()) %></option><% } %></select>
<label for="etablissementId">Établissement</label><select id="etablissementId" name="etablissementId" required><option value="">Choisir</option>
<% for (Etablissement e : etablissements) { %><option value="<%= e.id() %>"><%= Html.escape(e.nom()) %></option><% } %></select>
<section class="section"><h2>Paramètres</h2>
<% for (Parametre p : parametres) { String field = "tension_systolique".equals(p.code()) ? "tensionSystolique" : "tension_diastolique".equals(p.code()) ? "tensionDiastolique" : p.code(); if ("pulse".equals(field) || "temperature".equals(field) || "tensionSystolique".equals(field) || "tensionDiastolique".equals(field) || "poids".equals(field)) { %>
<label for="<%= field %>"><%= Html.escape(p.libelle()) %> (<%= Html.escape(p.unite()) %>)</label><input id="<%= field %>" name="<%= field %>" type="number" min="0.01" max="10000" step="0.01" required>
<% } } %></section>
<section class="section"><h2>Ordonnance</h2><div id="lignes"></div>
<button type="button" id="ajouter-ligne" <%= medicaments.isEmpty() ? "disabled" : "" %>>Ajouter une ligne</button></section>
<div class="form-actions"><button type="submit" <%= medicaments.isEmpty() ? "disabled" : "" %>>Enregistrer la consultation</button><a href="<%= request.getContextPath() %>/patients">Annuler</a></div></form>
<template id="ligne-template"><div class="ordonnance-ligne"><label>Médicament<select name="medicamentId" required><option value="">Choisir</option>
<% for (Medicament m : medicaments) { %><option value="<%= m.id() %>"><%= Html.escape(m.libelle()) %></option><% } %></select></label>
<label>Posologie<input name="posologie" maxlength="300" required placeholder="Indication du médecin"></label>
<label>Nombre de jours<input name="nbJours" type="number" min="1" max="365" required></label>
<button type="button" class="retirer-ligne">Retirer</button></div></template>
<script>const lignes=document.getElementById('lignes');function ajouter(){const fragment=document.getElementById('ligne-template').content.cloneNode(true);fragment.querySelector('.retirer-ligne').addEventListener('click',e=>e.target.closest('.ordonnance-ligne').remove());lignes.appendChild(fragment)}document.getElementById('ajouter-ligne').addEventListener('click',ajouter);ajouter();</script>
</main></body></html>
