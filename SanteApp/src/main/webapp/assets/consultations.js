const root = document.getElementById('consultations');
if (root) {
  const base = root.dataset.base;
  const id = root.dataset.patientId;
  fetch(`${base}/patients/fiche-data?id=${encodeURIComponent(id)}`, { credentials: 'same-origin' })
    .then(response => {
      if (!response.ok) throw new Error('La liste des consultations est indisponible.');
      return response.json();
    })
    .then(patient => {
      root.replaceChildren();
      if (!patient || !Array.isArray(patient.consultations) || patient.consultations.length === 0) {
        const empty = document.createElement('p');
        empty.textContent = 'Aucune consultation enregistrée.';
        root.appendChild(empty);
        return;
      }
      const list = document.createElement('ul');
      for (const consultation of patient.consultations) {
        const item = document.createElement('li');
        const link = document.createElement('a');
        link.href = `${base}/consultations/detail?id=${encodeURIComponent(consultation.id)}`;
        link.textContent = `${consultation.dateHeure} — ${consultation.medecin} — ${consultation.etablissement}`;
        item.appendChild(link);
        list.appendChild(item);
      }
      root.appendChild(list);
    })
    .catch(error => { root.textContent = error.message; });
}
