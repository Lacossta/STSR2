package org.kursach.prepared_statement.dao;

import org.kursach.connection.ConnectionManager;
import org.kursach.prepared_statement.model.Publisher;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class PublisherDao implements PreparedStatementDao<Publisher> {
    private static final Logger logger = Logger.getLogger(PublisherDao.class.getName());

    @Override
    public void insert(Publisher publisher) {
        final String query = "INSERT INTO publishers (name, city, foundation_year) VALUES (?, ?, ?)";
        try (PreparedStatement pStmt = ConnectionManager.getConnection().prepareStatement(query)) {
            pStmt.setString(1, publisher.getName());
            pStmt.setString(2, publisher.getCity());
            pStmt.setInt(3, publisher.getFoundationYear());
            pStmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Publisher getById(Long id) {
        // Реализация аналогична StudentDao
        return null;
    }

    @Override
    public void update(Publisher publisher) {
        // Реализация аналогична StudentDao
    }

    @Override
    public void delete(Long id) {
        final String query = "DELETE FROM publishers WHERE id = ?";
        try (PreparedStatement pStmt = ConnectionManager.getConnection().prepareStatement(query)) {
            pStmt.setLong(1, id);
            pStmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Publisher> getAll() {
        List<Publisher> publishers = new ArrayList<>();
        final String query = "SELECT * FROM publishers";
        try (PreparedStatement pStmt = ConnectionManager.getConnection().prepareStatement(query);
             ResultSet rs = pStmt.executeQuery()) {
            while (rs.next()) {
                Publisher p = new Publisher();
                p.setId(rs.getLong("id"));
                p.setName(rs.getString("name"));
                p.setCity(rs.getString("city"));
                p.setFoundationYear(rs.getInt("foundation_year"));
                publishers.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return publishers;
    }

    public List<Publisher> getByCity(String city) {
        List<Publisher> publishers = new ArrayList<>();
        final String query = "SELECT * FROM publishers WHERE city LIKE ?";
        try (PreparedStatement pStmt = ConnectionManager.getConnection().prepareStatement(query)) {
            pStmt.setString(1, city + "%");
            ResultSet rs = pStmt.executeQuery();
            while (rs.next()) {
                Publisher p = new Publisher();
                p.setId(rs.getLong("id"));
                p.setName(rs.getString("name"));
                p.setCity(rs.getString("city"));
                p.setFoundationYear(rs.getInt("foundation_year"));
                publishers.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return publishers;
    }
}
