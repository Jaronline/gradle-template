plugins {
	`kotlin-dsl`
}

repositories {
	gradlePluginPortal()
}

dependencies {
	subprojects.forEach(this::runtimeOnly)
}
