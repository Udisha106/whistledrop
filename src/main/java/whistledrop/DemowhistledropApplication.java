package whistledrop;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class DemowhistledropApplication {

	public static void main(String[] args) {
		// Postgres rejects the legacy "Asia/Calcutta" name; UTC is safe everywhere
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(DemowhistledropApplication.class, args);
	}
}