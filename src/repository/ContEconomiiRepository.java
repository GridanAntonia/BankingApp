package repository;

import models.ContEconomii;
import service.AuditService;
import java.sql.*;

public class ContEconomiiRepository implements GenericRepository<ContEconomii> {
    private static ContEconomiiRepository instance = null;
    private final Connection connection = DatabaseConfiguration.getConnection();
    private final AuditService auditService = AuditService.getInstance();

    private ContEconomiiRepository() {}

    public static ContEconomiiRepository getInstance() {
        if (instance == null) instance = new ContEconomiiRepository();
        return instance;
    }

    @Override
    public void create(ContEconomii cont) throws Exception {
        String sqlBancar = "INSERT INTO conturi_bancare (iban, id_client, sold, moneda) VALUES (?, ?, ?, ?)";
        String sqlEco = "INSERT INTO conturi_economii (iban, dobanda_anuala) VALUES (?, ?)";

        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlBancar)) {
                stmt1.setString(1, cont.getIban());
                stmt1.setString(2, cont.getTitular().getIdClient());
                stmt1.setDouble(3, cont.getSold());
                stmt1.setString(4, cont.getMoneda());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlEco)) {
                stmt2.setString(1, cont.getIban());
                stmt2.setDouble(2, cont.getDobandaAnuala());
                stmt2.executeUpdate();
            }
            connection.commit();
            auditService.logAction("DB CREATE: ContEconomii " + cont.getIban());
        } catch (SQLException e) {
            connection.rollback();
            throw new Exception("Eroare DB: " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public ContEconomii read(String iban) throws Exception {
        String sql = "SELECT cb.*, ce.* FROM conturi_economii ce JOIN conturi_bancare cb ON ce.iban = cb.iban WHERE ce.iban = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, iban);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new ContEconomii(
                        rs.getString("iban"), rs.getDouble("sold"), rs.getString("moneda"),
                        null, rs.getDouble("dobanda_anuala")
                );
            }
            throw new Exception("Contul economii nu a fost gasit!");
        }
    }

    @Override
    public void update(ContEconomii cont) throws Exception {
        String sql = "UPDATE conturi_bancare SET sold=? WHERE iban=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, cont.getSold());
            stmt.setString(2, cont.getIban());
            stmt.executeUpdate();
            auditService.logAction("DB UPDATE: ContEconomii " + cont.getIban());
        }
    }

    @Override
    public void delete(String iban) throws Exception {
        String sql = "DELETE FROM conturi_bancare WHERE iban = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, iban);
            stmt.executeUpdate();
        }
    }
}