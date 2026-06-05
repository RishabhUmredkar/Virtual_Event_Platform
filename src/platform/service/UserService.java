package platform.service;

import java.sql.SQLException;
import java.util.List;

import Model.RegisterUser;
import platform.repository.UserRepository;
import platform.util.PasswordHasher;

public class UserService {

    private final UserRepository userRepository = new UserRepository();

    public RegisterUser register(RegisterUser user) throws ClassNotFoundException, SQLException {
        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }
        if (isBlank(user.getEmail()) || isBlank(user.getPassword())) {
            throw new IllegalArgumentException("Email and password are required");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalStateException("A user with this email already exists");
        }
        user.setPassword(PasswordHasher.hash(user.getPassword()));
        userRepository.insert(user);
        return user;
    }

    public RegisterUser authenticate(String email, String password) throws ClassNotFoundException, SQLException {
        if (isBlank(email) || isBlank(password)) {
            return null;
        }
        RegisterUser user = userRepository.findByEmail(email);
        if (user == null || !PasswordHasher.matches(password, user.getPassword())) {
            return null;
        }
        return user;
    }

    public List<RegisterUser> listUsers() throws ClassNotFoundException, SQLException {
        return userRepository.findAll();
    }

    public List<RegisterUser> searchUsersByEmail(String email) throws ClassNotFoundException, SQLException {
        return userRepository.searchByEmail(email);
    }

    public RegisterUser getUserById(int id) throws ClassNotFoundException, SQLException {
        return userRepository.findById(id);
    }

    public RegisterUser getUserByEmail(String email) throws ClassNotFoundException, SQLException {
        return userRepository.findByEmail(email);
    }

    public int deleteUser(int id) throws ClassNotFoundException, SQLException {
        return userRepository.deleteById(id);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
