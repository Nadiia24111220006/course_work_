package com.mobilecompany.repository;

import com.mobilecompany.model.*;
import com.mobilecompany.util.DatabaseHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TariffRepository {
    private static final Logger logger = LoggerFactory.getLogger(TariffRepository.class);

    public void save(Tariff tariff) {
        String sql = "MERGE INTO tariffs AS target " +
                "USING (SELECT ? AS id) AS source ON (target.id = source.id) " +
                "WHEN MATCHED THEN UPDATE SET name = ?, price = ?, minutes = ?, sms = ?, internet = ? " +
                "WHEN NOT MATCHED THEN INSERT (id, name, price, minutes, sms, internet, tariff_type) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?);";

        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tariff.getId());
            pstmt.setString(2, tariff.getName());
            pstmt.setDouble(3, tariff.getMonthlyPrice());
            pstmt.setInt(4, tariff.getIncludedMinutes());
            pstmt.setInt(5, tariff.getIncludedSms());
            pstmt.setDouble(6, tariff.getIncludedInternetGB());
            pstmt.setString(7, tariff.getId());
            pstmt.setString(8, tariff.getName());
            pstmt.setDouble(9, tariff.getMonthlyPrice());
            pstmt.setInt(10, tariff.getIncludedMinutes());
            pstmt.setInt(11, tariff.getIncludedSms());
            pstmt.setDouble(12, tariff.getIncludedInternetGB());
            pstmt.setString(13, tariff.getClass().getSimpleName());

            pstmt.executeUpdate();
            logger.info("SQL: Тариф '{}' успішно синхронізовано з базою даних.", tariff.getName());
        } catch (SQLException e) {
            logger.error("SQL Помилка при збереженні тарифу '{}': {}", tariff.getName(), e.getMessage());
        }
    }

    public List<Tariff> findAll() {
        logger.debug("Запит на отримання всіх тарифів з БД...");
        List<Tariff> tariffs = new ArrayList<>();
        String sql = "SELECT t.*, (SELECT COUNT(*) FROM clients WHERE tariff_id = t.id) as client_count FROM tariffs t";

        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Tariff t = mapRowToTariff(rs);
                int count = rs.getInt("client_count");
                for (int i = 0; i < count; i++) t.addClient();
                tariffs.add(t);
            }
            logger.info("Завантажено {} тарифів з бази даних.", tariffs.size());
        } catch (SQLException e) {
            logger.error("Помилка при завантаженні списку тарифів: {}", e.getMessage());
        }
        return tariffs;
    }

    public boolean update(String id, String name, double price, int minutes, double internet, int sms) {
        String sql = "UPDATE tariffs SET name = ?, price = ?, minutes = ?, internet = ?, sms = ? WHERE id = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, price);
            pstmt.setInt(3, minutes);
            pstmt.setDouble(4, internet);
            pstmt.setInt(5, sms);
            pstmt.setString(6, id.trim());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("SQL: Тариф ID={} успішно оновлено.", id);
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Помилка оновлення тарифу ID={}: {}", id, e.getMessage());
            return false;
        }
    }

    public boolean delete(String id) {
        try (Connection conn = DatabaseHandler.getConnection()) {
            String sql1 = "DELETE FROM clients WHERE tariff_id = ?";
            String sql2 = "DELETE FROM tariffs WHERE id = ?";
            try (PreparedStatement p1 = conn.prepareStatement(sql1);
                 PreparedStatement p2 = conn.prepareStatement(sql2)) {
                p1.setString(1, id);
                p1.executeUpdate();
                p2.setString(1, id);
                boolean deleted = p2.executeUpdate() > 0;
                if (deleted) logger.warn("SQL: Тариф ID={} та його клієнти видалені.", id);
                return deleted;
            }
        } catch (SQLException e) {
            logger.error("Помилка видалення тарифу ID={}: {}", id, e.getMessage());
            return false;
        }
    }

    private Tariff mapRowToTariff(ResultSet rs) throws SQLException {
        String type = rs.getString("tariff_type");
        String id = rs.getString("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        int min = rs.getInt("minutes");
        int sms = rs.getInt("sms");
        double gb = rs.getDouble("internet");

        if (type.contains("Premium")) return new PremiumTariff(id, name, price, min, sms, gb, true, true, true);
        if (type.contains("Business")) return new BusinessTariff(id, name, price, min, sms, gb, true, true, true);
        return new BaseTariff(id, name, price, min, sms, gb, false, true);
    }

    public Tariff findById(String id) {
        String sql = "SELECT * FROM tariffs WHERE id = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRowToTariff(rs);
            }
        } catch (SQLException e) { logger.error("Помилка findById: {}", e.getMessage()); }
        return null;
    }
}