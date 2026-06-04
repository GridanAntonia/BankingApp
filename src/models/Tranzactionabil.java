package models;

public interface Tranzactionabil {
    void depunere(double suma);
    void retragere(double suma) throws Exception;
    double getSold();
}
