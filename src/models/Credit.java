package models;

public class Credit {
    private String idCredit;
    private double soldCreditRamas;
    private int luniRamase;
    private double rataLunara;

    public Credit(String idCredit, double soldInitial, int luniRamase, double rataLunara) {
        this.idCredit = idCredit;
        this.soldCreditRamas = soldInitial;
        this.luniRamase = luniRamase;
        this.rataLunara = rataLunara;
    }

    public void platesteAnticipat(double suma, boolean scadePerioada) {
        this.soldCreditRamas -= suma;
        if (scadePerioada) {
            int luniScazute = (int) (suma / this.rataLunara);
            this.luniRamase = Math.max(1, this.luniRamase - luniScazute);
        } else {
            this.rataLunara = this.soldCreditRamas / this.luniRamase;
        }
    }

    public String getIdCredit() { return idCredit; }
    public double getSoldCreditRamas() { return soldCreditRamas; }
    public int getLuniRamase() { return luniRamase; }
    public double getRataLunara() { return rataLunara; }
}