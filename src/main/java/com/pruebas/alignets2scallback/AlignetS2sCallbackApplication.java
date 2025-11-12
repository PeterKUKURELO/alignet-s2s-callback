package com.pruebas.alignets2scallback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AlignetS2sCallbackApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlignetS2sCallbackApplication.class, args);
        System.out.println("Servidor Alignet S2S iniciado en http://localhost:8080");
    }

}
