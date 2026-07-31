package com.lmb.backend;

import com.lmb.backend.entity.SuperAdministrator;
import com.lmb.backend.enums.RoleUser;
import com.lmb.backend.repository.SuperAdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

	@Bean
    CommandLineRunner initSuperAdministrator(SuperAdminRepository superAdminRepository) {
		return args -> {
			if (superAdminRepository.findByUsername("Administrator").isEmpty()) {
				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
				SuperAdministrator superAdministrator = new SuperAdministrator();
				superAdministrator.setUsername("Administrator");
				superAdministrator.setPassword(encoder.encode("admin"));
				superAdministrator.setNamaLengkap("Super Administrator");
				superAdministrator.setRoleUser(RoleUser.Super_Administrator);

				superAdminRepository.save(superAdministrator);
				System.out.println("Admin has been created");
			}

		};
	}
}