package models;

public class PersoanaJuridica extends Client {
    private String cui;
    private String numeCompanie;
    private String reprezentantLegal;

    public PersoanaJuridica(String idClient, String email, String telefon, String adresa, String cui, String numeCompanie, String reprezentantLegal) {
        super(idClient, email, telefon, adresa);
        this.setCui(cui);
        this.numeCompanie = numeCompanie;
        this.reprezentantLegal = reprezentantLegal;
    }

    public void setCui(String cui) {
        if (!cui.matches("^(RO)?\\d{2,10}$")) {
            throw new IllegalArgumentException("CUI-ul este invalid! Trebuie sa contina cifre si, optional, prefixul RO.");
        }
        this.cui = cui;
    }

    public String getCui() { return cui; }
    public String getNumeCompanie() { return numeCompanie; }
    public String getReprezentantLegal() { return reprezentantLegal; }
}
