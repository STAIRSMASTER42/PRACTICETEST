plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.charlesbaker"
version = "1.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

application {
    mainClass.set("com.charlesbaker.practicetester.PracticeTesterApp")
}

javafx {
    version = "21"
    modules("javafx.controls")
}

repositories {
    mavenCentral()
}
