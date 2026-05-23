package com.st2i.projectsmicroservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ProjectsMicroserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectsMicroserviceApplication.class, args);
    }

}
