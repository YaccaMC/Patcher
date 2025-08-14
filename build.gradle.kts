plugins {
    java
    `maven-publish`
}

group = "me.yaccamc.patcher"
version = "0.1.1"

repositories {
    mavenCentral()
    mavenLocal()
}

java {
    withJavadocJar()
    withSourcesJar()

    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

publishing {
    repositories {
        maven("https://repo.menthamc.com/repository/maven-releases/") {
            credentials(PasswordCredentials::class)
            name = "yacca"
        }
    }

    publications {
        create<MavenPublication>("maven") {
            groupId = project.group.toString()
            artifactId = project.name
            version = project.version.toString()

            from(components["java"])
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("org.eclipse.jgit:org.eclipse.jgit:7.3.0.202506031305-r")
}
