package in.alomgooddeals.shop.security;

import in.alomgooddeals.shop.dao.UserDao;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
/**
 * Loads user credentials from {@link UserDao} by normalized lowercase email during authentication.
 */
public class CustomUserDetailsService implements UserDetailsService {

    private final UserDao userDao;

    public CustomUserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userDao.findByEmail(email.toLowerCase())
                .map(AuthUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("No user with that email"));
    }
}
