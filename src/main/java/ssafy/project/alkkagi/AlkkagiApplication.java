package ssafy.project.alkkagi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AlkkagiApplication {

	public static void main(String[] args) {
		SpringApplication.run(AlkkagiApplication.class, args);
	}

}
