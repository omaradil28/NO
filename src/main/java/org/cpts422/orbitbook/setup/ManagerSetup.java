   package org.cpts422.orbitbook.setup;

   import org.cpts422.orbitbook.entities.User;
   import org.cpts422.orbitbook.entities.UserRole;
   import org.cpts422.orbitbook.repositories.UserRepository;
   import org.cpts422.orbitbook.services.PasswordHasher;
   import org.springframework.boot.CommandLineRunner;
   import org.springframework.stereotype.Component;

   @Component
   public class ManagerSetup implements CommandLineRunner {

       private static final String MANAGER_EMAIL = "manager@test.com";
       private static final String MANAGER_PASSWORD = "Passw0rd1";

       private final UserRepository userRepository;
       private final PasswordHasher passwordHasher;

       public ManagerSetup(UserRepository userRepository, PasswordHasher passwordHasher) {
           this.userRepository = userRepository;
           this.passwordHasher = passwordHasher;
       }

       @Override
       public void run(String... args) {
           if (userRepository.findByEmail(MANAGER_EMAIL).isEmpty()) {
               User manager = new User("Manager Profile", MANAGER_EMAIL,
                       UserRole.LAUNCH_MANIFEST_MANAGER);
               manager.setPasswordHash(passwordHasher.hash(MANAGER_PASSWORD));
               userRepository.save(manager);
           }
       }
   }