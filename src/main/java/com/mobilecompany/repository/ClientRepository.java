package com.mobilecompany.repository;

import com.mobilecompany.model.Client;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.util.DatabaseHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {
    private static final Logger logger = LoggerFactory.getLogger(ClientRepository.class);
    private final TariffRepository tariffRepository;

    public ClientRepository(TariffRepository tariffRepository) {
        this.tariffRepository = tariffRepository;
    }

    public static void save(Client client) {
        String sql = "MERGE INTO clients AS target " +
                "USING (SELECT ? AS id) AS source ON (target.id = source.id) " +
                "WHEN MATCHED THEN UPDATE SET tariff_id = ?, email = ? " +
                "WHEN NOT MATCHED THEN INSERT (id, name, phone, email, tariff_id, registration_date) " +
                "VALUES (?, ?, ?, ?, ?, ?);";

        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, client.getId());
            pstmt.setString(2, client.getTariff() != null ? client.getTariff().getId() : null);
            pstmt.setString(3, client.getEmail());
            pstmt.setString(4, client.getId());
            pstmt.setString(5, client.getName());
            pstmt.setString(6, client.getPhoneNumber());
            pstmt.setString(7, client.getEmail());
            pstmt.setString(8, client.getTariff() != null ? client.getTariff().getId() : null);
            pstmt.setTimestamp(9, java.sql.Timestamp.valueOf(client.getRegistrationDate()));

            pstmt.executeUpdate();
            logger.info("SQL: Клієнт '{}' успішно збережений/оновлений.", client.getName());
        } catch (SQLException e) {
            logger.error("SQL Помилка при збереженні клієнта: {}", e.getMessage());
        }
    }

    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Tariff t = tariffRepository.findById(rs.getString("tariff_id"));
                clients.add(new Client(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getTimestamp("registration_date").toLocalDateTime(),
                        t
                ));
            }
            logger.info("Завантажено {} клієнтів.", clients.size());
        } catch (SQLException e) {
            logger.error("Помилка при отриманні списку клієнтів: {}", e.getMessage());
        }
        return clients;
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            boolean deleted = pstmt.executeUpdate() > 0;
            if (deleted) logger.warn("SQL: Клієнт ID={} видалений.", id);
            return deleted;
        } catch (SQLException e) {
            logger.error("Помилка видалення клієнта ID={}: {}", id, e.getMessage());
            return false;
        }
    }
}