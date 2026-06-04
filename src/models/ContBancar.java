package models;

import java.util.Set;
import java.util.TreeSet;

public abstract class ContBancar implements Tranzactionabil {
    protected String iban;
    protected double sold;
    protected String moneda;
    protected Client titular;
    protected Set<Tranzactie> istoricTranzactii;

    public ContBancar(String iban, double sold, String moneda, Client titular) {
        this.setIban(iban);
        this.setSold(sold);
        this.setMoneda(moneda);
        this.titular = titular;
        this.istoricTranzactii = new TreeSet<>();
    }

    public ContBancar(double sold, String moneda, Client titular) {
        this.iban = genereazaIban();
        this.setSold(sold);
        this.setMoneda(moneda);
        this.titular = titular;
        this.istoricTranzactii = new TreeSet<>();
    }

    public void adaugaTranzactie(Tranzactie tranzactie) {
        this.istoricTranzactii.add(tranzactie);
    }

    @Override
    public void depunere(double suma) { this.sold += suma; }

    @Override
    public void retragere(double suma) throws Exception {
        if (suma > this.sold) {
            throw new Exception("Fonduri insuficiente!");
        }
        this.sold -= suma;
    }

    public void setIban(String iban) {
        if (!iban.matches("^RO\\d{2}[A-Z]{4}[A-Z0-9]{16}$")) {
            throw new IllegalArgumentException("Format IBAN invalid!");
        }
        this.iban = iban;
    }

    public void setSold(double sold) {
        if (sold < 0) {
            throw new IllegalArgumentException("Soldul initial nu poate fi negativ!");
        }
        this.sold = sold;
    }

    private String genereazaIban() {
        StringBuilder sb = new StringBuilder("RO");
        int cifreControl = (int) (Math.random() * 90) + 10;
        sb.append(cifreControl).append("OOPB");
        for (int i = 0; i < 16; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }

    public void setMoneda(String moneda) {
        if (!moneda.matches("^(RON|EUR|USD|GBP)$")) {
            throw new IllegalArgumentException("Moneda neacceptata! Folositi: RON, EUR, USD, sau GBP.");
        }
        this.moneda = moneda;
    }

    public String getIban() { return iban; }

    @Override
    public double getSold() { return sold; }

    public String getMoneda() { return moneda; }
    public Client getTitular() { return titular; }
    public Set<Tranzactie> getIstoricTranzactii() { return istoricTranzactii; }
}
