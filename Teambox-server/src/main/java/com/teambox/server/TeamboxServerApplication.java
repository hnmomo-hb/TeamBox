package com.teambox.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.teambox.server.mapper")
public class TeamboxServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TeamboxServerApplication.class, args);
    }

}
