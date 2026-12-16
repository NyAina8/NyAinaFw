package mg.sante.dto;

public class ConsultationFormDto {
    private Long patientId;
    private Long etablissementId;
    private Double pulse;
    private Double temperature;
    private Double tensionSystolique;
    private Double tensionDiastolique;
    private Double poids;

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getEtablissementId() { return etablissementId; }
    public void setEtablissementId(Long etablissementId) { this.etablissementId = etablissementId; }
    public Double getPulse() { return pulse; }
    public void setPulse(Double pulse) { this.pulse = pulse; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Double getTensionSystolique() { return tensionSystolique; }
    public void setTensionSystolique(Double tensionSystolique) { this.tensionSystolique = tensionSystolique; }
    public Double getTensionDiastolique() { return tensionDiastolique; }
    public void setTensionDiastolique(Double tensionDiastolique) { this.tensionDiastolique = tensionDiastolique; }
    public Double getPoids() { return poids; }
    public void setPoids(Double poids) { this.poids = poids; }
}
