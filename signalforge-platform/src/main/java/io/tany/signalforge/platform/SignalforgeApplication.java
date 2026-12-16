package io.tany.signalforge.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"io.tany.signalforge.platform",
								           "io.tany.signalforge.agent.runtime.client"})
public class SignalforgeApplication {

	public static void main(String[] args) {
		SpringApplication.run(SignalforgeApplication.class, args);
	}

}
