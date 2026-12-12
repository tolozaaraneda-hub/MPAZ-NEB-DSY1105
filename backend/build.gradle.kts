// Configuracion comun para los dos microservicios del proyecto MPAZ NEB.
plugins {
    id("org.springframework.boot") version "3.3.5" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")

    group = "cl.duoc.mpaz"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }

    // Se compila para Java 17 (el minimo que pide Spring Boot 3) usando el JDK
    // con el que se ejecuta Gradle. No se fija un toolchain para no obligar a
    // tener instalado exactamente el JDK 17: con el JDK 21 que trae Android
    // Studio el build funciona igual.
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    dependencies {
        "implementation"("org.springframework.boot:spring-boot-starter-web")
        "implementation"("org.springframework.boot:spring-boot-starter-data-jpa")
        "implementation"("org.springframework.boot:spring-boot-starter-validation")
        "runtimeOnly"("com.h2database:h2")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
