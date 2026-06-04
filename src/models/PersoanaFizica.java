package models;

public class PersoanaFizica extends Client {
    private String cnp;
    private String nume;
    private String prenume;
    private boolean hasMoneybackEnabled;

    public PersoanaFizica(String idClient, String email, String telefon, String adresa, String cnp, String nume, String prenume, boolean hasMoneybackEnabled) {
        super(idClient, email, telefon, adresa);
        this.cnp = cnp;
        this.nume = nume;
        this.prenume = prenume;
        this.hasMoneybackEnabled = hasMoneybackEnabled;
    }

    public String getCnp() { return cnp; }
    public String getNume() { return nume; }
    public String getPrenume() { return prenume; }
    public boolean isMoneybackEnabled() { return hasMoneybackEnabled; }
    public void setMoneybackEnabled(boolean hasMoneybackEnabled) { this.hasMoneybackEnabled = hasMoneybackEnabled; }
}
