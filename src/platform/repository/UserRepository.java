package platform.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Model.RegisterUser;
import platform.util.Db;

public class UserRepository {

    public int insert(RegisterUser user) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO RegisterUser(first_name, last_name, email, password) VALUES (?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFirst_name());
            ps.setString(2, user.getLast_name());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            int rows = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return rows;
        }
    }

    public RegisterUser findByEmail(String email) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM RegisterUser WHERE email = ?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public RegisterUser findById(int id) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM RegisterUser WHERE id = ?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByEmail(String email) throws ClassNotFoundException, SQLException {
        return findByEmail(email) != null;
    }

    public boolean authenticate(String email, String password) throws ClassNotFoundException, SQLException {
        RegisterUser user = findByEmail(email);
        if (user == null) {
            return false;
        }
        return platform.util.PasswordHasher.matches(password, user.getPassword());
    }

    public List<RegisterUser> findAll() throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM RegisterUser ORDER BY id ASC";
        List<RegisterUser> users = new ArrayList<>();
        try (Connection con = Db.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(map(rs));
            }
        }
        return users;
    }

    public List<RegisterUser> searchByEmail(String email) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM RegisterUser WHERE email LIKE ? ORDER BY id ASC";
        List<RegisterUser> users = new ArrayList<>();
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + email + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(map(rs));
                }
            }
        }
        return users;
    }

    public int deleteById(int id) throws ClassNotFoundException, SQLException {
        String sql = "DELETE FROM RegisterUser WHERE id = ?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    private RegisterUser map(ResultSet rs) throws SQLException {
        return new RegisterUser(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("password"));
    }
}
