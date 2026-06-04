package service;

import models.*;
import java.util.UUID;

public class CreditService {
    private final AuditService auditService = AuditService.getInstance();

    public void executaPlataAnticipata(ContCurent contSursa, Credit credit, double suma, boolean scadePerioada) throws Exception {
        if (suma <= 0) {
            throw new Exception("Suma pentru plata anticipata trebuie sa fie pozitiva.");
        }

        if (contSursa.getSold() < suma) {
            auditService.logAction("Plata anticipata esuata - Fonduri insuficiente");
            throw new Exception("Nu ai suficiente fonduri in contul curent.");
        }

        contSursa.retragere(suma);
        contSursa.adaugaTranzactie(new Tranzactie(UUID.randomUUID().toString().substring(0, 8), suma, TipTranzactie.PLATA_ANTICIPATA_CREDIT, "Rambursare anticipată credit " + credit.getIdCredit()));

        credit.platesteAnticipat(suma, scadePerioada);

        String actiune = scadePerioada ? "scadere perioada" : "scadere rata";
        auditService.logAction("Plata anticipata credit reusita (" + actiune + ") suma: " + suma);
    }
}