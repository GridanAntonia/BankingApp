package repository;

import models.Tranzactie;
import models.TipTranzactie;
import service.AuditService;
import java.sql.*;

public class TranzactieRepository implements GenericRepository<Tranzactie> {
    private static TranzactieRepository instance = null;
    private final Connection connection = DatabaseConfiguration.getConnection();
    private final AuditService auditService = AuditService.getInstance();

    private TranzactieRepository() {}

    public static TranzactieRepository getInstance() {
        if (instance == null) instance = new TranzactieRepository();
        return instance;
    }

    public void createPentruCont(Tranzactie t, String ibanCont) throws Exception {
        String sql = "INSERT INTO tranzactii (id_tranzactie, iban_cont, suma, tip_tranzactie, detalii, timestamp) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, t.getIdTranzactie());
            stmt.setString(2, ibanCont);
            stmt.setDouble(3, t.getSuma());
            stmt.setString(4, t.getTipTranzactie().name());
            stmt.setString(5, t.getDetalii());
            stmt.setTimestamp(6, Timestamp.valueOf(t.getTimestamp()));
            stmt.executeUpdate();
            auditService.logAction("DB CREATE: Tranzactie");
        }
    }

    @Override
    public void create(Tranzactie entity) throws Exception {
        throw new Exception("Foloseste metoda createPentruCont pentru a oferi IBAN-ul.");
    }

    @Override
    public Tranzactie read(String id) throws Exception {
        String sql = "SELECT * FROM tranzactii WHERE id_tranzactie = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Tranzactie(
                        rs.getString("id_tranzactie"), rs.getDouble("suma"),
                        TipTranzactie.valueOf(rs.getString("tip_tranzactie")), rs.getString("detalii")
                );
            }
            throw new Exception("Tranzactia nu a fost gasita!");
        }
    }

    @Override
    public void update(Tranzactie entity) throws Exception {
        throw new Exception("Operatiune interzisa: Nu se modifica tranzactiile!");
    }

    @Override
    public void delete(String id) throws Exception {
        throw new Exception("Operatiune interzisa: Nu se sterg tranzactiile!");
    }
}