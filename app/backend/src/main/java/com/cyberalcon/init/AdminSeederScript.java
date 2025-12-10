package com.cyberalcon.init;



import com.cyberalcon.entity.UserAccount;
import com.cyberalcon.repository.UserAccountRepository;
import com.cyberalcon.service.PasswordService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AdminSeederScript implements CommandLineRunner {

    private final UserAccountRepository userRepo;
    private final PasswordService passwordService;

    public AdminSeederScript(UserAccountRepository userRepo, PasswordService passwordService) {
        this.userRepo = userRepo;
        this.passwordService = passwordService;
    }

    @Override
    public void run(String... args) {

        if (userRepo.findByUsername("admin2").isEmpty()) {

            UserAccount admin = new UserAccount();
            admin.setUsername("admin2");
            admin.setEmail("admin2@system.com");
            admin.setPasswordHash(passwordService.hashPassword("Admin@2"));
            admin.setRoles("ADMIN");
            admin.setActive(true);
            admin.setLocked(false);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            

            userRepo.save(admin);

            System.out.println("🔐 Default admin created (password encrypted)");
        }
    }
}
