package spring.stages;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Les données sont dans la base : importer d'abord bd/portail_stages.sql
@SpringBootApplication
public class GestionStagesApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionStagesApplication.class, args);
	}
}
