plugins {
	`kotlin-dsl`
}

repositories {
	exclusiveContent {
		forRepository { maven("https://maven.blamejared.com/") }
		filter {
			includeGroup("net.mezzdev.java-formatting")
			includeModule("net.mezzdev.gradle", "JavaFormatting")
		}
	}
	mavenCentral()
	gradlePluginPortal()
	maven("https://maven.jaronline.dev/releases") {
		name = "jaronline"
	}
}

dependencies {
	implementation(libs.jaronline.build.logic)
	implementation(libs.plugin.changelog)
	implementation(libs.plugin.spotless.changelog)
}

gradlePlugin {
	plugins {
		register("buildProperties") {
			id = "dev.jaronline.build-properties"
			implementationClass = "dev.jaronline.gradle.build.BuildPropertiesPlugin"
		}
		register("changelog") {
			id = "dev.jaronline.changelog"
			implementationClass = "dev.jaronline.gradle.project.ChangelogPlugin"
		}
		register("project") {
			id = "dev.jaronline.project"
			implementationClass = "dev.jaronline.gradle.project.ProjectPlugin"
		}
		register("test") {
			id = "dev.jaronline.test"
			implementationClass = "dev.jaronline.gradle.test.TestPlugin"
		}
	}
}

sourceSets {
	named("main") {
		java.setSrcDirs(listOf<String>())
		resources.setSrcDirs(listOf<String>())
	}
	named("test") {
		java.setSrcDirs(listOf<String>())
		kotlin.setSrcDirs(listOf<String>())
		resources.setSrcDirs(listOf<String>())
	}
}
