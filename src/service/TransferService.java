package service;

import models.ContBancar;
import models.TipTranzactie;
import models.Tranzactie;
import java.util.UUID;

public class TransferService {
    private final AuditService auditService = AuditService.getInstance();

    private static final double TAXA_TRANSFER_EXTERN = 5.0;

    public void transferBancar(ContBancar sursa, ContBancar destinatie, double suma) throws Exception {
        if (suma <= 0) {
            throw new Exception("Suma de transferat trebuie sa fie pozitiva.");
        }

        if (sursa.getSold() < suma) {
            auditService.logAction("Transfer intern esuat - Fonduri insuficiente");
            throw new Exception("Fonduri insuficiente");
        }

        sursa.retragere(suma);
        destinatie.depunere(suma);

        String referinta = UUID.randomUUID().toString().substring(0, 8);

        sursa.adaugaTranzactie(new Tranzactie(referinta, suma, TipTranzactie.TRANSFER_TRIMIS, "Transfer intern catre IBAN: " + destinatie.getIban()));
        destinatie.adaugaTranzactie(new Tranzactie(referinta, suma, TipTranzactie.TRANSFER_PRIMIT, "Transfer intern de la IBAN: " + sursa.getIban()));

        auditService.logAction("Transfer intern realizat cu succes (" + suma + " " + sursa.getMoneda() + ")");
    }

    public void transferBancar(ContBancar sursa, String ibanDestinatieExtern, double suma) throws Exception {
        if (suma <= 0) {
            throw new Exception("Suma de transferat trebuie să fie pozitiva.");
        }

        double totalDePlata = suma + TAXA_TRANSFER_EXTERN;

        if (sursa.getSold() < totalDePlata) {
            auditService.logAction("Transfer extern esuat - Fonduri insuficiente");
            throw new Exception("Fonduri insuficiente.");
        }

        sursa.retragere(totalDePlata);

        String referinta = UUID.randomUUID().toString().substring(0, 8);

        sursa.adaugaTranzactie(new Tranzactie(referinta, suma, TipTranzactie.TRANSFER_TRIMIS, "Transfer extern catre IBAN: " + ibanDestinatieExtern));
        sursa.adaugaTranzactie(new Tranzactie(referinta + "-TAX", TAXA_TRANSFER_EXTERN, TipTranzactie.RETRAGERE, "Comision transfer interbancar"));

        auditService.logAction("Transfer extern realizat cu succes (" + suma + " + taxa " + TAXA_TRANSFER_EXTERN + ")");
    }

    public void plataFacturaComerciant(ContBancar sursa, ContBancar destinatie, double suma, String detaliiFactura) throws Exception {
        if (suma <= 0) {
            throw new Exception("Suma de transferat trebuie sa fie pozitiva.");
        }

        if (!(sursa.getTitular() instanceof models.PersoanaFizica)) {
            throw new Exception("Doar Persoanele fizice pot folosi acest serviciu.");
        }
        if (!(destinatie.getTitular() instanceof models.PersoanaJuridica)) {
            throw new Exception("Destinatarul trebuie sa fie o Persoana juridica.");
        }

        if (sursa.getSold() < suma) {
            auditService.logAction("Fonduri insuficiente pentru a plati factura");
            throw new Exception("Fonduri insuficiente");
        }

        sursa.retragere(suma);
        destinatie.depunere(suma);

        String referinta = UUID.randomUUID().toString().substring(0, 8);
        models.PersoanaJuridica companie = (models.PersoanaJuridica) destinatie.getTitular();
        models.PersoanaFizica pf = (models.PersoanaFizica) sursa.getTitular();

        sursa.adaugaTranzactie(new Tranzactie(referinta, suma, TipTranzactie.TRANSFER_TRIMIS, "Plata factura " + detaliiFactura + " catre " + companie.getNumeCompanie()));
        destinatie.adaugaTranzactie(new Tranzactie(referinta, suma, TipTranzactie.TRANSFER_PRIMIT, "Incasare factura " + detaliiFactura + " de la IBAN: " + sursa.getIban()));

        auditService.logAction("Plata factura realizata cu succes");

        if (pf.isMoneybackEnabled()) {
            models.ContEconomii contEconomiiGasit = null;

            for (models.ContBancar cont : pf.getPortofoliuConturi()) {
                if (cont instanceof models.ContEconomii) {
                    contEconomiiGasit = (models.ContEconomii) cont;
                    break;
                }
            }

            if (contEconomiiGasit != null) {
                double bonus = suma * 0.01;
                contEconomiiGasit.depunere(bonus);
                contEconomiiGasit.adaugaTranzactie(new Tranzactie(UUID.randomUUID().toString().substring(0, 8), bonus, TipTranzactie.MONEYBACK_BONUS, "Cashback 1% din plata facturii " + detaliiFactura));
                auditService.logAction("Moneyback");
            } else {
                auditService.logAction("Moneyback ratat - Clientul nu are cont de economii deschis");
            }
        }
    }
}