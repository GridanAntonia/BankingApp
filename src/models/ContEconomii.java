package models;

public class ContEconomii extends ContBancar {
    private double dobandaAnuala;

    public ContEconomii(String iban, double sold, String moneda, Client titular, double dobandaAnuala) {
        super(iban, sold, moneda, titular);
        this.dobandaAnuala = dobandaAnuala;
    }

    public ContEconomii(double sold, String moneda, Client titular, double dobandaAnuala) {
        super(sold, moneda, titular);
        this.dobandaAnuala = dobandaAnuala;
    }

    public void adaugaDobandaLunara() {
        double dobandaLunara = this.sold * (dobandaAnuala / 100 / 12);
        this.depunere(dobandaLunara);
    }

    public double getDobandaAnuala() { return dobandaAnuala; }
    public void setDobandaAnuala(double dobandaAnuala) { this.dobandaAnuala = dobandaAnuala; }
}
