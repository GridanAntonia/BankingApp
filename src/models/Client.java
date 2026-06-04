package models;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public abstract class Client {
    protected String idClient;
    protected String email;
    protected String telefon;
    protected String adresa;
    protected LocalDate dataInregistrarii;
    protected List<ContBancar> portofoliuConturi;

    public Client(String idClient, String email, String telefon, String adresa) {
        this.idClient = idClient;
        this.setEmail(email);
        this.setTelefon(telefon);
        this.adresa = adresa;
        this.dataInregistrarii = LocalDate.now();
        this.portofoliuConturi = new ArrayList<>();
    }

    public void adaugaContInPortofoliu(ContBancar cont) {
        this.portofoliuConturi.add(cont);
    }

    public List<ContBancar> getPortofoliuConturi() {
        return portofoliuConturi;
    }

    public void setTelefon(String telefon) {
        if (!telefon.matches("^0\\d{9}$")) {
            throw new IllegalArgumentException("Numarul de telefon trebuie sa aiba fix 10 cifre si sa inceapa cu 0!");
        }
        this.telefon = telefon;
    }

    public void setEmail(String email) {
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Format de email invalid!");
        }
        this.email = email;
    }

    public String getIdClient() { return idClient; }
    public String getEmail() { return email; }
    public String getTelefon() { return telefon; }
    public String getAdresa() { return adresa; }
}