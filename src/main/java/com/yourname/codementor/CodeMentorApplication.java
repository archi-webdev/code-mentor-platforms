package com.yourname.codementor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories// ← Эта аннотация запускает Spring Boot!
public class CodeMentorApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeMentorApplication.class, args);  // ← Эта строка запускает всё!
    }
}