package models;

public class ContCurent extends ContBancar {
    private double limitaCheltuieliLunara;
    private double cheltuieliLunaCurenta;

    public ContCurent(String iban, double sold, String moneda, Client titular, double limitaCheltuieliLunara) {
        super(iban, sold, moneda, titular);
        this.limitaCheltuieliLunara = limitaCheltuieliLunara;
    }

    public ContCurent(double sold, String moneda, Client titular, double limitaCheltuieliLunara) {
        super(sold, moneda, titular);
        this.limitaCheltuieliLunara = limitaCheltuieliLunara;
    }

    public boolean poateEfectuaPlata(double suma) {
        if (limitaCheltuieliLunara == 0) return sold >= suma;
        return (cheltuieliLunaCurenta + suma <= limitaCheltuieliLunara) && (sold >= suma);
    }

    public void inregistreazaCheltuiala(double suma) {
        this.cheltuieliLunaCurenta += suma;
    }

    public void reseteazaCheltuieliLunare() {
        this.cheltuieliLunaCurenta = 0.0;
    }


    public double getLimitaCheltuieliLunara() { return limitaCheltuieliLunara; }
    public void setLimitaCheltuieliLunara(double limitaCheltuieliLunara) { this.limitaCheltuieliLunara = limitaCheltuieliLunara; }
    public double getCheltuieliLunaCurenta() { return cheltuieliLunaCurenta; }
}
