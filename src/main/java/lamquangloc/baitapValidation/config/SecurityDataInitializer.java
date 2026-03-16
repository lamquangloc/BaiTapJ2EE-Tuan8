package lamquangloc.baitapValidation.config;

import lamquangloc.baitapValidation.model.Account;
import lamquangloc.baitapValidation.model.Role;
import lamquangloc.baitapValidation.repository.AccountRepository;
import lamquangloc.baitapValidation.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SecurityDataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public SecurityDataInitializer(AccountRepository accountRepository,
                                   RoleRepository roleRepository,
                                   PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role roleUser = roleRepository.findByName("USER").orElseGet(() -> {
            Role role = new Role();
            role.setName("USER");
            return roleRepository.save(role);
        });

        Role roleAdmin = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.setName("ADMIN");
            return roleRepository.save(role);
        });

        if (accountRepository.findByLoginName("user").isEmpty()) {
            Account user = new Account();
            user.setLoginName("user");
            user.setPassword(passwordEncoder.encode("123456"));
            user.getRoles().add(roleUser);
            accountRepository.save(user);
        }

        if (accountRepository.findByLoginName("admin").isEmpty()) {
            Account admin = new Account();
            admin.setLoginName("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.getRoles().add(roleAdmin);
            accountRepository.save(admin);
        }
    }
}
