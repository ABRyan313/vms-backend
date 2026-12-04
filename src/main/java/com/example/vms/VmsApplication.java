package com.example.vms;

import com.example.vms.config.S3StorageProperties;
import com.example.vms.config.StorageProperties;
import com.example.vms.service.files.StorageService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@EnableConfigurationProperties({
		StorageProperties.class,
		S3StorageProperties.class
})
@SpringBootApplication
public class VmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(VmsApplication.class, args);
	}

	@Bean
	CommandLineRunner init(StorageService storageService) {
		return (args) ->
			storageService.init();
	}
}