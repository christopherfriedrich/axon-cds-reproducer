package reproducer.axon.cds;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CdsApplication {

	public static void main(String[] args) {
		System.setProperty("disable-axoniq-console-message", "true");
		SpringApplication.run(CdsApplication.class, args);
	}

}
