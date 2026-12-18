import dev.jaronline.gradle.formatting.baseJaronlineRules
import dev.jaronline.gradle.project.changelog.defaultReleaseNotesFile
import dev.jaronline.gradle.project.changelog.monorepoVersionPrefix
import dev.jaronline.gradle.project.changelog.semverIntroduction
import dev.jaronline.gradle.project.versionedJaronlineManifest
import dev.jaronline.gradle.test.defaultTestLogging
import dev.jaronline.gradle.test.junitJupiter
import dev.jaronline.gradle.test.junitPlatform

plugins {
	id("dev.jaronline.build-properties")
	alias(libs.plugins.jaronline.project)
	alias(libs.plugins.jaronline.changelog)
	alias(libs.plugins.jaronline.formatting)
	alias(libs.plugins.sonar)
}

if (buildProperties.projectVersion.isPresent) {
	spotlessChangelog.forceNextVersion(buildProperties.projectVersion.get())
}

group = buildProperties.groupId.get()
version = spotlessChangelog.versionNext

sonar {
	properties {
		for ((key, value) in buildProperties.sonar.get().toMap()) {
			property(key, value)
		}
	}
}

spotless {
	ratchetFrom = "origin/main"

	kotlinGradle {
		target(
			"*.gradle.kts",
			"build-logic/*.gradle.kts",
			// Remove this line if you don't have any subprojects
			*subprojects.map { "${it.projectDir.name}/*.gradle.kts" }.toTypedArray(),
		)
		baseJaronlineRules()
	}

	kotlin {
		target("*/src/*/kotlin/**/*.kt")
		baseJaronlineRules()
	}
}

javaFormatting {
	target("*/src/*/java/**/*.java")
	all()
}

dependencies {
	testImplementation(junitJupiter("api", libs.versions.junit.get()))
	testRuntimeOnly(junitJupiter("engine"))
	testRuntimeOnly(junitPlatform("launcher"))
}

repositories {
	mavenCentral()
}

dependencyLocking {
	lockAllConfigurations()
}

tasks.test {
	useJUnitPlatform()
	defaultTestLogging()
}

changelog {
	monorepoVersionPrefix(project)
	semverIntroduction()
	defaultReleaseNotesFile()
	repositoryUrl.set(buildProperties.githubUrl)
}

allprojects {
	tasks.withType<Jar>().configureEach {
		versionedJaronlineManifest()
	}

	tasks.withType<JavaCompile>().configureEach {
		options.release.set(JavaVersion.toVersion(libs.versions.java.get()).majorVersion.toInt())
	}

	plugins.withId("java") {
		java {
			toolchain {
				languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get()))
			}
		}
	}

	plugins.withId("idea") {
		idea {
			module {
				isDownloadSources = true
				isDownloadJavadoc = false
			}
		}
	}

	plugins.withId("eclipse") {
		eclipse {
			classpath {
				isDownloadSources = true
				isDownloadJavadoc = false
			}
		}
	}
}
