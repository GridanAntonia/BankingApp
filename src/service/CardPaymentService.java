package service;

import models.*;
import java.util.UUID;

public class CardPaymentService {
    private final AuditService auditService = AuditService.getInstance();

    public void efectueazaPlataCuCardul(Card card, String pinIntrodus, double suma, ContEconomii contEconomiiDestinatie) throws Exception {
        ContCurent cont = card.getContAtasat();

        if (!card.esteValid()){
            auditService.logAction("Plata esuata");
            throw new Exception("Cardul este blocat sau expirat!");
        }
        if (!card.verificaPin(pinIntrodus)) {
            auditService.logAction("Plata esuata - PIN gresit");
            throw new Exception("PIN incorect!");
        }

        if (!cont.poateEfectuaPlata(suma)) {
            auditService.logAction("Plata esuata - Fonduri insuficiente");
            throw new Exception("Fonduri insuficiente");
        }

        cont.retragere(suma);
        cont.inregistreazaCheltuiala(suma);
        cont.adaugaTranzactie(new Tranzactie(UUID.randomUUID().toString().substring(0, 8), suma, TipTranzactie.PLATA_CARD, "Plata cu card terminat in " + card.getNumarCard().substring(12)));

        auditService.logAction("Plata card efectuata cu succes: " + suma + " " + cont.getMoneda());

        proceseazaMoneyback(cont.getTitular(), suma, contEconomiiDestinatie);
    }

    private void proceseazaMoneyback(Client titular, double sumaCheltuita, ContEconomii destinatie) {
        if (titular instanceof PersoanaFizica && destinatie != null) {
            PersoanaFizica pf = (PersoanaFizica) titular;

            if (pf.isMoneybackEnabled()) {
                double bonus = sumaCheltuita * 0.01;
                destinatie.depunere(bonus);
                destinatie.adaugaTranzactie(new Tranzactie(UUID.randomUUID().toString().substring(0, 8), bonus, TipTranzactie.MONEYBACK_BONUS, "Cashback 1% din plata card"));
                auditService.logAction("Moneyback generat si transferat in contul de economii");
            }
        }
    }
}