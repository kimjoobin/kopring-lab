plugins {
	`java-library`
	kotlin("plugin.jpa")
	id("com.google.devtools.ksp")
}

val querydslVersion = "7.9"

dependencies {
	api("org.springframework.boot:spring-boot-starter-data-jpa")
	api("io.github.openfeign.querydsl:querydsl-jpa:$querydslVersion")
	ksp("io.github.openfeign.querydsl:querydsl-ksp-codegen:$querydslVersion")
	implementation("org.springframework:spring-web")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	runtimeOnly("org.flywaydb:flyway-mysql")
	runtimeOnly("com.mysql:mysql-connector-j")
}
