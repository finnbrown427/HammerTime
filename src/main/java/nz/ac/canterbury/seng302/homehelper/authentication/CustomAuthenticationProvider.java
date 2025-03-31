package nz.ac.canterbury.seng302.homehelper.authentication;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


/**
 * Custom Authentication Provider class, to allow for handling authentication in any way we see fit.
 * In this case using our existing {@link Account}
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    /**
     * Account service for custom authentication using our own user objects
     */
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;

    /**
     *
     * @param accountService User service for custom authentication using our own user objects to be injected in
     */
    public CustomAuthenticationProvider(AccountService accountService) {
        super();
        this.accountService = accountService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Custom authentication implementation
     * @param authentication An implementation object that must have non-empty email (name) and password (credentials)
     * @return A new {@link UsernamePasswordAuthenticationToken} if email and password are valid with users authorities
     */
    @Override
    public Authentication authenticate(Authentication authentication) {
        String email = String.valueOf(authentication.getName());
        String password = String.valueOf(authentication.getCredentials());

        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            throw new BadCredentialsException("Bad Credentials");
        }

        Account a = accountService.getAccountByEmail(email);
        if (a == null) {
            throw new BadCredentialsException("Invalid username or password");
        }
        String storedPassword = a.getPassword();
        if (passwordEncoder.matches(password, storedPassword) || password.equals(storedPassword)) {
            return new UsernamePasswordAuthenticationToken(a.getEmail(), null, a.getAuthorities());

        } else {
            throw new BadCredentialsException("Bad Credentials");
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }

}


