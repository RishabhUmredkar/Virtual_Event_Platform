package Dao;

import java.sql.SQLException;
import java.util.List;

import Model.RegisterUser;
import platform.repository.UserRepository;
import platform.service.UserService;

public class UserDao {

    private final UserService userService = new UserService();
    private final UserRepository userRepository = new UserRepository();

    public int insert(RegisterUser user) throws ClassNotFoundException, SQLException {
        return userService.register(user) != null ? 1 : 0;
    }

    public boolean checkUser(RegisterUser user) throws SQLException, ClassNotFoundException {
        return userService.authenticate(user.getEmail(), user.getPassword()) != null;
    }

    public List<RegisterUser> getAllUserData() throws ClassNotFoundException, SQLException {
        return userRepository.findAll();
    }

    public List<RegisterUser> searchUserByEmail(String email) throws ClassNotFoundException, SQLException {
        return userRepository.searchByEmail(email);
    }

    public int delete(int id) throws ClassNotFoundException, SQLException {
        return userService.deleteUser(id);
    }

    public RegisterUser getOneUser(int id) throws ClassNotFoundException, SQLException {
        return userService.getUserById(id);
    }

    public RegisterUser getOneUserByEmail(String email) throws ClassNotFoundException, SQLException {
        return userService.getUserByEmail(email);
    }
}
