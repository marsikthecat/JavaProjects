plugins {
    java
    application
    id("org.openjfx.javafxplugin")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

dependencies {
    implementation("io.github.cdimascio:dotenv-java:3.2.0")
    implementation("org.kordamp.ikonli:ikonli-javafx:12.3.1")
    implementation("org.kordamp.ikonli:ikonli-fontawesome5-pack:12.3.1")
    implementation("com.google.code.gson:gson:2.13.1")
}

application {
    mainModule.set("projects.passwordmanager")
    mainClass.set("projects.passwordmanager.Launcher")
}

javafx {
    version = "21.0.6"
    modules = listOf("javafx.controls", "javafx.fxml")
}

tasks.withType<Test> {
    useJUnitPlatform()
}