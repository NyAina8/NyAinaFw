package mg.sante.controller;

import mg.nyainafw.annotation.Authentification;
import mg.nyainafw.annotation.MyController;
import mg.nyainafw.annotation.Role;
import mg.nyainafw.annotation.UrlMapping;
import mg.nyainafw.mapping.UrlHTTPMethod;
import mg.nyainafw.model.ModelView;
import mg.sante.dto.MedicamentFormDto;
import mg.sante.model.Medicament;
import mg.sante.repository.MedicamentRepository;

@MyController
public class MedicamentController {
    private final MedicamentRepository medicaments = new MedicamentRepository();

    @UrlMapping("/medicaments") @Authentification @Role("medecin")
    public ModelView list() {
        ModelView view = new ModelView("/WEB-INF/views/medicaments");
        view.addObject("medicaments", medicaments.all());
        return view;
    }

    @UrlMapping("/medicaments/detail") @Authentification @Role("medecin")
    public ModelView detail(Long id) {
        Medicament medicament = id == null ? null : medicaments.findById(id);
        if (medicament == null) return ModelView.redirect("/medicaments");
        ModelView view = new ModelView("/WEB-INF/views/medicament-detail");
        view.addObject("medicament", medicament);
        return view;
    }

    @UrlMapping("/medicaments/new") @Authentification @Role("medecin")
    public ModelView newForm() { return form(null, "", null); }

    @UrlMapping("/medicaments/edit") @Authentification @Role("medecin")
    public ModelView edit(Long id) {
        Medicament item = id == null ? null : medicaments.findById(id);
        return item == null ? ModelView.redirect("/medicaments") : form(id, item.libelle(), null);
    }

    @UrlMapping(value = "/medicaments/create", httpMethod = UrlHTTPMethod.POST)
    @Authentification @Role("medecin")
    public ModelView create(MedicamentFormDto medicamentFormDto) {
        try { return ModelView.redirect("/medicaments/detail?id=" + medicaments.create(medicamentFormDto.getLibelle())); }
        catch (IllegalArgumentException e) { return form(null, medicamentFormDto.getLibelle(), e.getMessage()); }
    }

    @UrlMapping(value = "/medicaments/update", httpMethod = UrlHTTPMethod.POST)
    @Authentification @Role("medecin")
    public ModelView update(Long id, MedicamentFormDto medicamentFormDto) {
        if (id == null) return ModelView.redirect("/medicaments");
        try {
            return medicaments.update(id, medicamentFormDto.getLibelle())
                    ? ModelView.redirect("/medicaments/detail?id=" + id) : ModelView.redirect("/medicaments");
        } catch (IllegalArgumentException e) { return form(id, medicamentFormDto.getLibelle(), e.getMessage()); }
    }

    @UrlMapping(value = "/medicaments/delete", httpMethod = UrlHTTPMethod.POST)
    @Authentification @Role("medecin")
    public ModelView delete(Long id) {
        if (id != null) {
            try { medicaments.delete(id); }
            catch (IllegalArgumentException e) {
                ModelView view = list();
                view.addObject("error", e.getMessage());
                return view;
            }
        }
        return ModelView.redirect("/medicaments");
    }

    private ModelView form(Long id, String libelle, String error) {
        ModelView view = new ModelView("/WEB-INF/views/medicament-form");
        view.addObject("id", id);
        view.addObject("libelle", libelle);
        view.addObject("error", error);
        return view;
    }
}
