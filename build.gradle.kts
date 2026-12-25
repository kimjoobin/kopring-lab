import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
	kotlin("jvm") version "2.4.21" apply false
	kotlin("plugin.spring") version "2.4.21" apply false
	kotlin("plugin.jpa") version "2.4.21" apply false
	id("com.google.devtools.ksp") version "2.3.16" apply false
	id("org.springframework.boot") version "4.2.1" apply false
	id("io.spring.dependency-management") version "1.1.7" apply false
}

subprojects {
	apply(plugin = "org.jetbrains.kotlin.jvm")
	apply(plugin = "org.jetbrains.kotlin.plugin.spring")
	apply(plugin = "io.spring.dependency-management")

	group = "com.joobin"
	version = "0.0.1-SNAPSHOT"

	repositories {
		mavenCentral()
	}

	configure<JavaPluginExtension> {
		toolchain {
			languageVersion = JavaLanguageVersion.of(25)
		}
	}

	configure<KotlinJvmProjectExtension> {
		compilerOptions {
			freeCompilerArgs.addAll("-Xjsr305=strict", "-Xemit-jvm-type-annotations")
		}
	}

	configure<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension> {
		imports {
			mavenBom(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES)
		}
	}

	dependencies {
		"implementation"("org.jetbrains.kotlin:kotlin-reflect")
		"testImplementation"("org.jetbrains.kotlin:kotlin-test-junit5")
		"testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
	}

	// compose.yaml이 루트에 있어서 작업 디렉터리를 루트로 맞춘다
	tasks.withType<Test> {
		useJUnitPlatform()
		workingDir = rootDir
	}
	tasks.withType<org.springframework.boot.gradle.tasks.run.BootRun> {
		workingDir = rootDir
	}
}
