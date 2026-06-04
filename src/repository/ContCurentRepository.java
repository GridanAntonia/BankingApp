package repository;

import models.ContCurent;
import service.AuditService;
import java.sql.*;

public class ContCurentRepository implements GenericRepository<ContCurent> {
    private static ContCurentRepository instance = null;
    private final Connection connection = DatabaseConfiguration.getConnection();
    private final AuditService auditService = AuditService.getInstance();

    private ContCurentRepository() {}

    public static ContCurentRepository getInstance() {
        if (instance == null) instance = new ContCurentRepository();
        return instance;
    }

    @Override
    public void create(ContCurent cont) throws Exception {
        String sqlBancar = "INSERT INTO conturi_bancare (iban, id_client, sold, moneda) VALUES (?, ?, ?, ?)";
        String sqlCurent = "INSERT INTO conturi_curente (iban, limita_cheltuieli, cheltuieli_luna_curenta) VALUES (?, ?, ?)";

        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlBancar)) {
                stmt1.setString(1, cont.getIban());
                stmt1.setString(2, cont.getTitular().getIdClient());
                stmt1.setDouble(3, cont.getSold());
                stmt1.setString(4, cont.getMoneda());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlCurent)) {
                stmt2.setString(1, cont.getIban());
                stmt2.setDouble(2, cont.getLimitaCheltuieliLunara());
                stmt2.setDouble(3, cont.getCheltuieliLunaCurenta());
                stmt2.executeUpdate();
            }
            connection.commit();
            auditService.logAction("DB CREATE: ContCurent " + cont.getIban());
        } catch (SQLException e) {
            connection.rollback();
            throw new Exception("Eroare DB: " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public ContCurent read(String iban) throws Exception {
        String sql = "SELECT cb.*, cc.* FROM conturi_curente cc JOIN conturi_bancare cb ON cc.iban = cb.iban WHERE cc.iban = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, iban);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new ContCurent(
                        rs.getString("iban"), rs.getDouble("sold"), rs.getString("moneda"),
                        null, rs.getDouble("limita_cheltuieli")
                );
            }
            throw new Exception("Contul nu a fost gasit");
        }
    }

    @Override
    public void update(ContCurent cont) throws Exception {
        String sqlBancar = "UPDATE conturi_bancare SET sold=? WHERE iban=?";
        String sqlCurent = "UPDATE conturi_curente SET cheltuieli_luna_curenta=? WHERE iban=?";
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlBancar)) {
                stmt1.setDouble(1, cont.getSold());
                stmt1.setString(2, cont.getIban());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlCurent)) {
                stmt2.setDouble(1, cont.getCheltuieliLunaCurenta());
                stmt2.setString(2, cont.getIban());
                stmt2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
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