package repository;

import models.PersoanaJuridica;
import service.AuditService;
import java.sql.*;

public class PersoanaJuridicaRepository implements GenericRepository<PersoanaJuridica> {
    private static PersoanaJuridicaRepository instance = null;
    private final Connection connection = DatabaseConfiguration.getConnection();
    private final AuditService auditService = AuditService.getInstance();

    private PersoanaJuridicaRepository() {}

    public static PersoanaJuridicaRepository getInstance() {
        if (instance == null) instance = new PersoanaJuridicaRepository();
        return instance;
    }

    @Override
    public void create(PersoanaJuridica pj) throws Exception {
        String sqlClient = "INSERT INTO clienti (id_client, email, telefon, adresa) VALUES (?, ?, ?, ?)";
        String sqlJuridica = "INSERT INTO persoane_juridice (id_client, cui, nume_companie, reprezentant_legal) VALUES (?, ?, ?, ?)";

        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlClient)) {
                stmt1.setString(1, pj.getIdClient());
                stmt1.setString(2, pj.getEmail());
                stmt1.setString(3, pj.getTelefon());
                stmt1.setString(4, pj.getAdresa());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlJuridica)) {
                stmt2.setString(1, pj.getIdClient());
                stmt2.setString(2, pj.getCui());
                stmt2.setString(3, pj.getNumeCompanie());
                stmt2.setString(4, pj.getReprezentantLegal());
                stmt2.executeUpdate();
            }
            connection.commit();
            auditService.logAction("DB CREATE: PersoanaJuridica " + pj.getIdClient());
        } catch (SQLException e) {
            connection.rollback();
            throw new Exception("Eroare DB: " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public PersoanaJuridica read(String id) throws Exception {
        String sql = "SELECT c.*, pj.* FROM persoane_juridice pj JOIN clienti c ON pj.id_client = c.id_client WHERE pj.id_client = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new PersoanaJuridica(
                        rs.getString("id_client"), rs.getString("email"), rs.getString("telefon"),
                        rs.getString("adresa"), rs.getString("cui"), rs.getString("nume_companie"),
                        rs.getString("reprezentant_legal")
                );
            }
            throw new Exception("Compania nu a fost gasita!");
        }
    }

    @Override
    public void update(PersoanaJuridica pj) throws Exception {
        String sqlClient = "UPDATE clienti SET email=?, telefon=?, adresa=? WHERE id_client=?";
        String sqlJuridica = "UPDATE persoane_juridice SET reprezentant_legal=? WHERE id_client=?";
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlClient)) {
                stmt1.setString(1, pj.getEmail());
                stmt1.setString(2, pj.getTelefon());
                stmt1.setString(3, pj.getAdresa());
                stmt1.setString(4, pj.getIdClient());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlJuridica)) {
                stmt2.setString(1, pj.getReprezentantLegal());
                stmt2.setString(2, pj.getIdClient());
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
    public void delete(String id) throws Exception {
        String sql = "DELETE FROM clienti WHERE id_client = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        }
    }
}