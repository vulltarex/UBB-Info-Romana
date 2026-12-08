plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "ro.ubbcluj.cs.map"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.7")
}

javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml")
}

sourceSets {
    main {
        java {
            srcDirs("src")
            exclude("main/resources/**")
        }
        resources {
            // FXML windows live next to their controllers, in src/ui/gui
            srcDirs("src")
            include("**/*.fxml", "**/*.css")
        }
    }
    test {
        java {
            srcDirs("test")
        }
    }
}

application {
    mainClass.set("app.Main")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
