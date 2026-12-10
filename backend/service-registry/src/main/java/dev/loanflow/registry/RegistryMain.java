package dev.loanflow.registry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.cloud.netflix.eureka.server.EnableEurekaServer
public class RegistryMain {
  public static void main(String[] args) {
    SpringApplication.run(RegistryMain.class, args);
  }
}
