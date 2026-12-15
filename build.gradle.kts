import dev.jaronline.gradle.formatting.baseJaronlineRules
import dev.jaronline.gradle.project.changelog.defaultReleaseNotesFile
import dev.jaronline.gradle.project.changelog.monorepoVersionPrefix
import dev.jaronline.gradle.project.changelog.semverIntroduction
import dev.jaronline.gradle.test.defaultTestLogging
import dev.jaronline.gradle.test.junitJupiter
import dev.jaronline.gradle.test.junitPlatform

plugins {
	id("dev.jaronline.project")
	alias(libs.plugins.jaronline.changelog)
	alias(libs.plugins.jaronline.formatting)
	alias(libs.plugins.sonar)
}

if (buildProperties.projectVersion.isPresent) {
	spotlessChangelog.forceNextVersion(buildProperties.projectVersion.get())
}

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
