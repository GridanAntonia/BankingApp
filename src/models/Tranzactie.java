package models;

import java.time.LocalDateTime;

import java.time.LocalDateTime;

public class Tranzactie implements Comparable<Tranzactie> {
    private String idTranzactie;
    private double suma;
    private TipTranzactie tipTranzactie;
    private LocalDateTime timestamp;
    private String detalii;

    public Tranzactie(String idTranzactie, double suma, TipTranzactie tipTranzactie, String detalii) {
        this.idTranzactie = idTranzactie;
        this.setSuma(suma);
        this.tipTranzactie = tipTranzactie;
        this.setDetalii(detalii);
        this.timestamp = LocalDateTime.now();
    }

    public String getIdTranzactie() { return idTranzactie; }
    public double getSuma() { return suma; }
    public TipTranzactie getTipTranzactie() { return tipTranzactie; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDetalii() { return detalii; }

    @Override
    public int compareTo(Tranzactie t) {
        int comparareDupaTimp = t.timestamp.compareTo(this.timestamp);
        if (comparareDupaTimp == 0) {
            return this.idTranzactie.compareTo(t.idTranzactie);
        }
        return comparareDupaTimp;
    }

    public void setSuma(double suma) {
        if (suma <= 0) {
            throw new IllegalArgumentException("Suma unei tranzactii trebuie sa fie strict mai mare decat 0!");
        }
        this.suma = suma;
    }

    public void setDetalii(String detalii) {
        if (detalii == null || detalii.trim().isEmpty()) {
            throw new IllegalArgumentException("Detaliile tranzactiei nu pot fi goale!");
        }
        if (detalii.length() > 255) {
            throw new IllegalArgumentException("Maxim 255 caractere.");
        }
        this.detalii = detalii;
    }
}


