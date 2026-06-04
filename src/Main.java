import models.*;
import repository.*;
import service.AuditService;

import java.util.Scanner;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean ruleaza = true;

        PersoanaFizicaRepository pfRepo = PersoanaFizicaRepository.getInstance();
        PersoanaJuridicaRepository pjRepo = PersoanaJuridicaRepository.getInstance();
        ContCurentRepository contCurentRepo = ContCurentRepository.getInstance();
        ContEconomiiRepository contEcoRepo = ContEconomiiRepository.getInstance();
        TranzactieRepository tranzactieRepo = TranzactieRepository.getInstance();

        System.out.println("=========================================");
        System.out.println("  BINE AI VENIT ");
        System.out.println("=========================================");

        while (ruleaza) {
            System.out.println("\n--- MENIU PRINCIPAL ---");
            System.out.println("[CREARE]");
            System.out.println(" 1. Inregistreaza Persoana Fizica");
            System.out.println(" 2. Inregistreaza Persoana Juridica (Companie)");
            System.out.println(" 3. Deschide Cont Curent");
            System.out.println(" 4. Deschide Cont de Economii");
            System.out.println("[CITIRE & ACTUALIZARE]");
            System.out.println(" 5. Cauta Client (dupa ID)");
            System.out.println(" 6. Depunere Numerar");
            System.out.println(" 7. Efectuare Transfer Bancar");
            System.out.println("[STERGERE]");
            System.out.println(" 8. Inchide un Cont Bancar (Stergere)");
            System.out.println(" 9. Sterge un Client din Sistem");
            System.out.println("[IESIRE]");
            System.out.println(" 0. Iesire din aplicatie");
            System.out.print(" Alege o optiune: ");

            String optiune = scanner.nextLine();

            try {
                switch (optiune) {
                    case "1":
                        System.out.println("\n--- INREGISTRARE PERSOANA FIZICA ---");
                        System.out.print("ID Client (ex: PF-001): "); String idPf = scanner.nextLine();
                        System.out.print("Nume: "); String nume = scanner.nextLine();
                        System.out.print("Prenume: "); String prenume = scanner.nextLine();

                        String cnp = citesteCuValidare(scanner,
                                "CNP (13 cifre): ",
                                "^\\d{13}$",
                                "CNP-ul trebuie sa contina fix 13 cifre!");

                        String emailPf = citesteCuValidare(scanner,
                                "Email: ",
                                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-zA-Z]{2,}$",
                                "Format de email invalid!");

                        String telPf = citesteCuValidare(scanner,
                                "Telefon (ex: 07...): ",
                                "^0\\d{9}$",
                                "Numarul trebuie sa aiba 10 cifre si sa inceapa cu 0!");

                        PersoanaFizica pf = new PersoanaFizica(idPf, emailPf, telPf, "Adresa RO", cnp, nume, prenume, true);
                        pfRepo.create(pf);
                        System.out.println("Persoana Fizica salvata in BD!");
                        break;

                    case "2":
                        System.out.println("\n--- INREGISTRARE PERSOANA JURIDICA ---");
                        System.out.print("ID Companie (ex: PJ-001): "); String idPj = scanner.nextLine();
                        System.out.print("Nume Companie: "); String numeComp = scanner.nextLine();
                        System.out.print("Reprezentant Legal: "); String rep = scanner.nextLine();

                        String cui = citesteCuValidare(scanner,
                                "CUI (ex: RO123456): ",
                                "^(RO)?\\d{2,10}$",
                                "CUI-ul trebuie sa contina cifre si optional prefixul 'RO'!");

                        String emailPj = citesteCuValidare(scanner,
                                "Email: ",
                                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-zA-Z]{2,}$",
                                "Format de email invalid!");

                        String telPj = citesteCuValidare(scanner,
                                "Telefon: ",
                                "^0\\d{9}$",
                                "Numarul trebuie sa aiba 10 cifre si sa inceapa cu 0!");

                        PersoanaJuridica pj = new PersoanaJuridica(idPj, emailPj, telPj, "Adresa Sediu", cui, numeComp, rep);
                        pjRepo.create(pj);
                        System.out.println("Companie salvata in BD!");
                        break;

                    case "3":
                        System.out.println("\n--- DESCHIDERE CONT CURENT ---");
                        System.out.print("ID Titular (Fizic sau Juridic): ");
                        String idTitularCc = scanner.nextLine();
                        System.out.print("Limita cheltuieli lunara (RON): ");
                        double limita = Double.parseDouble(scanner.nextLine());

                        Client titularCc = pfRepo.read(idTitularCc);

                        ContCurent cc = new ContCurent(0.0, "RON", titularCc, limita);

                        contCurentRepo.create(cc);

                        System.out.println("Cont Curent creat cu succes!");
                        System.out.println("IBAN-ul alocat automat este: " + cc.getIban());
                        break;

                    case "4":
                        System.out.println("\n--- DESCHIDERE CONT ECONOMII ---");
                        System.out.print("ID Titular: ");
                        String idTitularCe = scanner.nextLine();
                        System.out.print("Dobanda anuala (%): ");
                        double dobanda = Double.parseDouble(scanner.nextLine());

                        Client titularCe = pfRepo.read(idTitularCe);

                        ContEconomii ce = new ContEconomii(0.0, "RON", titularCe, dobanda);

                        contEcoRepo.create(ce);

                        System.out.println("Cont de Economii creat cu succes!");
                        System.out.println("IBAN-ul alocat automat este: " + ce.getIban());
                        break;

                    case "5":
                        System.out.println("\n--- CAUTARE CLIENT ---");
                        System.out.print("Introdu ID-ul: "); String idCautat = scanner.nextLine();

                        PersoanaFizica clientGasit = pfRepo.read(idCautat);
                        System.out.println("Client gasit: " + clientGasit.getNume() + " " + clientGasit.getPrenume());
                        System.out.println("Detalii: CNP " + clientGasit.getCnp() + " | Telefon: " + clientGasit.getTelefon());
                        break;

                    case "6":
                        System.out.println("\n--- DEPUNERE NUMERAR ---");
                        System.out.print("IBAN Cont Curent: "); String ibanDepunere = scanner.nextLine();
                        System.out.print("Suma: "); double sumaDepusa = Double.parseDouble(scanner.nextLine());

                        ContCurent contD = contCurentRepo.read(ibanDepunere);
                        contD.setSold(contD.getSold() + sumaDepusa);
                        contCurentRepo.update(contD);

                        Tranzactie tDep = new Tranzactie("TRZ-" + UUID.randomUUID().toString().substring(0, 5), sumaDepusa, TipTranzactie.DEPUNERE, "Depunere la ghiseu");
                        tranzactieRepo.createPentruCont(tDep, ibanDepunere);
                        System.out.println("Depunere reusita! Noul sold: " + contD.getSold() + " " + contD.getMoneda());
                        break;

                    case "7":
                        System.out.println("\n--- TRANSFER BANCAR ---");
                        System.out.print("IBAN Expeditor (Cont Curent): "); String ibanSursa = scanner.nextLine();
                        System.out.print("IBAN Destinatar (Cont Curent): "); String ibanDest = scanner.nextLine();
                        System.out.print("Suma de transferat: "); double sumaTransfer = Double.parseDouble(scanner.nextLine());

                        ContCurent contSursa = contCurentRepo.read(ibanSursa);
                        ContCurent contDest = contCurentRepo.read(ibanDest);

                        if (contSursa.getSold() < sumaTransfer) {
                            throw new Exception("Fonduri insuficiente pentru a efectua transferul!");
                        }

                        contSursa.setSold(contSursa.getSold() - sumaTransfer);
                        contDest.setSold(contDest.getSold() + sumaTransfer);

                        contCurentRepo.update(contSursa);
                        contCurentRepo.update(contDest);

                        Tranzactie tRetragere = new Tranzactie("TRZ-" + UUID.randomUUID().toString().substring(0,5), sumaTransfer, TipTranzactie.RETRAGERE, "Transfer catre " + ibanDest);
                        Tranzactie tIncasare = new Tranzactie("TRZ-" + UUID.randomUUID().toString().substring(0,5), sumaTransfer, TipTranzactie.DEPUNERE, "Incasare de la " + ibanSursa);

                        tranzactieRepo.createPentruCont(tRetragere, ibanSursa);
                        tranzactieRepo.createPentruCont(tIncasare, ibanDest);

                        System.out.println("Transfer finalizat cu succes!");
                        break;

                    case "8":
                        System.out.println("\n--- INCHIDERE CONT ---");
                        System.out.print("Introdu IBAN-ul contului de sters: "); String ibanStergere = scanner.nextLine();
                        contCurentRepo.delete(ibanStergere);
                        System.out.println("Contul a fost sters definitiv din baza de date.");
                        break;

                    case "9":
                        System.out.println("\n--- STERGERE CLIENT ---");
                        System.out.print("Introdu ID-ul clientului de sters: "); String idStergere = scanner.nextLine();
                        pfRepo.delete(idStergere);
                        System.out.println("Clientul (si conturile/istoricul aferent) a fost sters!");
                        break;

                    case "0":
                        System.out.println("Aplicatia se inchide. Toate datele au fost salvate in PostgreSQL. La revedere!");
                        ruleaza = false;
                        break;

                    default:
                        System.out.println("Optiune invalida! Alege o cifra intre 0 si 9.");
                }
            } catch (NumberFormatException e) {
                System.out.println("EROARE: Suma sau valoarea introdusa nu este un numar valid!");
            } catch (IllegalArgumentException e) {
                System.out.println("EROARE VALIDARE DATE: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("EROARE OPERATIUNE: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static String citesteCuValidare(Scanner scanner, String mesajAfisat, String regex, String mesajEroare) {
        String input;
        while (true) {
            System.out.print(mesajAfisat);
            input = scanner.nextLine();

            if (input.matches(regex)) {
                return input;
            } else {
                System.out.println("EROARE: " + mesajEroare);
            }
        }
    }
}