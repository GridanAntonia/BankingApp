package models;

import java.time.LocalDate;

import java.time.LocalDate;

public class Card {
    private String numarCard;
    private String pin;
    private LocalDate dataExpirare;
    private StatusCard status;
    private ContCurent contAtasat;

    public Card(String numarCard, String pin, LocalDate dataExpirare, ContCurent contAtasat) {
        this.numarCard = numarCard;
        this.pin = pin;
        this.dataExpirare = dataExpirare;
        this.status = StatusCard.ACTIV;
        this.contAtasat = contAtasat;
    }

    public boolean verificaPin(String pinIntrodus) {
        return this.pin.equals(pinIntrodus);
    }

    public boolean esteValid() {
        return this.status == StatusCard.ACTIV && LocalDate.now().isBefore(this.dataExpirare);
    }

    public String getNumarCard() { return numarCard; }
    public StatusCard getStatus() { return status; }
    public void setStatus(StatusCard status) { this.status = status; }
    public ContCurent getContAtasat() { return contAtasat; }
}