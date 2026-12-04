package io.github.jossegonnza.pase.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RestaurantUserDetailsService implements UserDetailsService {

    private final UserAccountRepository accounts;

    public RestaurantUserDetailsService(UserAccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return accounts.findByEmailIgnoreCase(email)
                .map(account -> new RestaurantUser(account.getEmail(), account.getPasswordHash(),
                        account.isEnabled(), account.getRestaurantId()))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }
}
