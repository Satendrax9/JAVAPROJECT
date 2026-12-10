package in.alomgooddeals.shop.service;

import in.alomgooddeals.shop.dao.UserDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.model.Role;
import in.alomgooddeals.shop.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
/**
 * Handles customer account registration with duplicate-email checks and BCrypt password hashing.
 */
public class UserService {

    private final UserDao userDao;
    private final PasswordEncoder encoder;

    public UserService(UserDao userDao, PasswordEncoder encoder) {
        this.userDao = userDao;
        this.encoder = encoder;
    }

    public long registerCustomer(String fullName, String email, String phone, String rawPassword) {
        if (userDao.findByEmail(email).isPresent()) {
            throw new BadRequestException("This email is already registered");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new BadRequestException("Password must have at least 8 characters");
        }
        User u = new User();
        u.setFullName(fullName);
        u.setEmail(email.toLowerCase());
        u.setPhone(phone);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRole(Role.CUSTOMER);          // admins are created only by the owner
        return userDao.insert(u);
    }
}
