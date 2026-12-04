package com.pureesencie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PureesencieApplication {

	public static void main(String[] args) {
		SpringApplication.run(PureesencieApplication.class, args);
	}

}