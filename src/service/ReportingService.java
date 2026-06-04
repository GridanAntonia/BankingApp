package service;

import models.ContBancar;
import models.TipTranzactie;
import models.Tranzactie;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class ReportingService {
    private final AuditService auditService = AuditService.getInstance();

    public void genereazaExtrasDeCont(ContBancar cont) {
        System.out.println("\n=========================================================");
        System.out.println("                 EXTRAS DE CONT");
        System.out.println("=========================================================");
        System.out.println("Titular: " + cont.getTitular().getEmail());
        System.out.println("IBAN: " + cont.getIban());
        System.out.println("Sold curent: " + cont.getSold() + " " + cont.getMoneda());
        System.out.println("---------------------------------------------------------");
        System.out.println("Istoric Tranzactii:");

        if (cont.getIstoricTranzactii().isEmpty()) {
            System.out.println(" Nu exista tranzactii inregistrate pe acest cont.");
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

            for (Tranzactie t : cont.getIstoricTranzactii()) {
                String dataFormatata = t.getTimestamp().format(formatter);

                String semn = esteCheltuiala(t.getTipTranzactie()) ? "-" : "+";

                System.out.printf("[%s] %s | %s%.2f %s | %s\n",
                        dataFormatata,
                        t.getTipTranzactie(),
                        semn,
                        t.getSuma(),
                        cont.getMoneda(),
                        t.getDetalii());
            }
        }
        System.out.println("=========================================================\n");

        auditService.logAction("Generare extras de cont pentru IBAN: " + cont.getIban());
    }

    public void afiseazaRaportCheltuieliLunare(ContBancar cont) {
        System.out.println("\n=== Raport Cheltuieli Lunare | IBAN: " + cont.getIban() + " ===");

        Map<String, Double> cheltuieliPeLuni = new HashMap<>();

        for (Tranzactie t : cont.getIstoricTranzactii()) {
            if (esteCheltuiala(t.getTipTranzactie())) {
                String anulSiLuna = t.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                cheltuieliPeLuni.put(anulSiLuna, cheltuieliPeLuni.getOrDefault(anulSiLuna, 0.0) + t.getSuma());
            }
        }

        if (cheltuieliPeLuni.isEmpty()) {
            System.out.println("Nicio cheltuiala inregistrata pe acest cont.");
        } else {
            for (Map.Entry<String, Double> entry : cheltuieliPeLuni.entrySet()) {
                System.out.printf("Luna: %s | Total cheltuit: %.2f %s\n", entry.getKey(), entry.getValue(), cont.getMoneda());
            }
        }
        System.out.println("=========================================================");

        auditService.logAction("Generare raport cheltuieli vizualizat");
    }

    private boolean esteCheltuiala(TipTranzactie tip) {
        return tip == TipTranzactie.RETRAGERE ||
                tip == TipTranzactie.TRANSFER_TRIMIS ||
                tip == TipTranzactie.PLATA_CARD ||
                tip == TipTranzactie.PLATA_ANTICIPATA_CREDIT;
    }


}
