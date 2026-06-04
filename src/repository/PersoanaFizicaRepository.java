package repository;

import models.PersoanaFizica;
import service.AuditService;
import java.sql.*;

public class PersoanaFizicaRepository implements GenericRepository<PersoanaFizica> {
    private static PersoanaFizicaRepository instance = null;
    private final Connection connection = DatabaseConfiguration.getConnection();
    private final AuditService auditService = AuditService.getInstance();

    private PersoanaFizicaRepository() {}

    public static PersoanaFizicaRepository getInstance() {
        if (instance == null) instance = new PersoanaFizicaRepository();
        return instance;
    }

    @Override
    public void create(PersoanaFizica pf) throws Exception {
        String sqlClient = "INSERT INTO clienti (id_client, email, telefon, adresa) VALUES (?, ?, ?, ?)";
        String sqlFizica = "INSERT INTO persoane_fizice (id_client, cnp, nume, prenume, has_moneyback) VALUES (?, ?, ?, ?, ?)";

        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlClient)) {
                stmt1.setString(1, pf.getIdClient());
                stmt1.setString(2, pf.getEmail());
                stmt1.setString(3, pf.getTelefon());
                stmt1.setString(4, pf.getAdresa());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlFizica)) {
                stmt2.setString(1, pf.getIdClient());
                stmt2.setString(2, pf.getCnp());
                stmt2.setString(3, pf.getNume());
                stmt2.setString(4, pf.getPrenume());
                stmt2.setBoolean(5, pf.isMoneybackEnabled());
                stmt2.executeUpdate();
            }
            connection.commit();
            auditService.logAction("DB CREATE: PersoanaFizica " + pf.getIdClient());
        } catch (SQLException e) {
            connection.rollback();
            throw new Exception("Eroare DB: " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public PersoanaFizica read(String id) throws Exception {
        String sql = "SELECT c.*, pf.* FROM persoane_fizice pf JOIN clienti c ON pf.id_client = c.id_client WHERE pf.id_client = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new PersoanaFizica(
                        rs.getString("id_client"), rs.getString("email"), rs.getString("telefon"),
                        rs.getString("adresa"), rs.getString("cnp"), rs.getString("nume"),
                        rs.getString("prenume"), rs.getBoolean("has_moneyback")
                );
            }
            throw new Exception("Client inexistent!");
        }
    }

    @Override
    public void update(PersoanaFizica pf) throws Exception {
        String sqlClient = "UPDATE clienti SET email=?, telefon=?, adresa=? WHERE id_client=?";
        String sqlFizica = "UPDATE persoane_fizice SET has_moneyback=? WHERE id_client=?";
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement stmt1 = connection.prepareStatement(sqlClient)) {
                stmt1.setString(1, pf.getEmail());
                stmt1.setString(2, pf.getTelefon());
                stmt1.setString(3, pf.getAdresa());
                stmt1.setString(4, pf.getIdClient());
                stmt1.executeUpdate();
            }
            try (PreparedStatement stmt2 = connection.prepareStatement(sqlFizica)) {
                stmt2.setBoolean(1, pf.isMoneybackEnabled());
                stmt2.setString(2, pf.getIdClient());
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