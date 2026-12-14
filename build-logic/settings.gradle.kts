dependencyResolutionManagement {
	versionCatalogs {
		register("libs") {
			from(files("../gradle/libs.versions.toml"))
		}
	}
}

rootProject.name = "build-logic"
include(
	"build-properties",
	"project",
	// Remove this along with the test directory if you don't need to test
	"test",
)
