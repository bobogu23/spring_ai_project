package org.example.ai.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// scanBasePackages 扩到 org.example.ai, 覆盖 org.example.ai.rag 等平级子包
@SpringBootApplication(scanBasePackages = "org.example.ai")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);

    }

}
