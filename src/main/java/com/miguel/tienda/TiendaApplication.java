package com.miguel.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication: anotación principal que activa tres cosas a la vez:
//
//   @Configuration:
//       Esta clase puede definir beans de Spring (con @Bean).
//
//   @EnableAutoConfiguration:
//       Spring Boot analiza el classpath y configura automáticamente todo lo que detecta.
//       Por ejemplo: si ve H2 en el classpath → configura DataSource.
//       Si ve spring-boot-starter-web → configura Tomcat, Jackson, MVC...
//       Si ve spring-data-jpa → configura EntityManager, transacciones...
//       Todo esto sin que escribas ninguna configuración XML ni Java adicional.
//
//   @ComponentScan:
//       Escanea este paquete (com.miguel.tienda) y todos sus subpaquetes buscando
//       clases con @Component, @Service, @Repository, @Controller, @RestController...
//       Cada una que encuentre la registra como bean en el contenedor de Spring.
//       Por eso no tienes que declarar manualmente cada clase — basta con poner la anotación.
@SpringBootApplication
public class TiendaApplication {

    // Punto de entrada de la aplicación — el main() estándar de Java.
    // SpringApplication.run() hace tres cosas:
    //   1. Crea el ApplicationContext (el contenedor de Spring con todos los beans).
    //   2. Ejecuta la autoconfiguración.
    //   3. Arranca el servidor Tomcat embebido en el puerto 8080.
    // Todo esto en ~4 segundos — no necesitas instalar ningún servidor por separado.
    public static void main(String[] args) {
        SpringApplication.run(TiendaApplication.class, args);
    }
}
