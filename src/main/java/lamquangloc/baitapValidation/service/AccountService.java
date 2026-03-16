package lamquangloc.baitapValidation.service;

import lamquangloc.baitapValidation.model.Account;
import lamquangloc.baitapValidation.model.Role;
import lamquangloc.baitapValidation.repository.AccountRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AccountService implements UserDetailsService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByLoginName(username)
            .orElseThrow(() -> new UsernameNotFoundException("Could not find user: " + username));

        Set<GrantedAuthority> authorities = account.getRoles().stream()
            .map(Role::getName)
            .map(roleName -> roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName)
            .map(SimpleGrantedAuthority::new)
            .collect(Collectors.toSet());

        return User.withUsername(account.getLoginName())
            .password(account.getPassword())
            .authorities(authorities)
            .build();
    }
}
