package nz.ac.canterbury.seng302.homehelper.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class AuthenticationService {

    /**
     * Checks if the user is authenticated and has the specified role.
     * @param auth the Authentication object representing the current user's authentication state
     * @param role the role to check for (e.g., "ROLE_USER", "ROLE_AUTHENTICATED")
     * @return true if the user is authenticated and has the specified role, false otherwise
     */
    public Boolean checkUserAuthAndRole(Authentication auth, String role) {
        return auth != null && auth.isAuthenticated() && auth.getAuthorities().contains(new SimpleGrantedAuthority(role));
    }
}
