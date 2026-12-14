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
	// Remove this along with the kotlin directory if you don't need kotlin
	"kotlin",
	// Remove this along with the test directory if you don't need to test
	"test",
	// Remove this along with the report directory if you don't need test coverage
	"report",
)
