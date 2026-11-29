import net.ltgt.gradle.errorprone.errorprone

plugins {
    `java-library`
    alias(libs.plugins.error.prone) apply false
    alias(libs.plugins.versions)
}

tasks.wrapper {
    gradleVersion = libs.versions.gradle.get()
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "jacoco")
    apply(plugin = "maven-publish")
    apply(plugin = "net.ltgt.errorprone")

    base {
        archivesName = "${rootProject.name}-${project.name}"
    }

    repositories {
        mavenCentral()
    }

    configure<JavaPluginExtension> {
        // https://docs.gradle.org/current/userguide/toolchains.html
        toolchain {
            languageVersion = JavaLanguageVersion.of(27)
            // Use Eclipse Temurin (provided by Adoptium).
            vendor = JvmVendorSpec.ADOPTIUM
        }

        withSourcesJar()
        withJavadocJar()
    }

    configurations.all {
        resolutionStrategy.failOnDynamicVersions()

        // Exclude logback provided via spring.
        exclude(group = "ch.qos.logback", module = "logback-classic")

    }

    afterEvaluate {
        dependencies {
            implementation(platform(libs.spring.boot.bom))

            "api"(libs.jspecify)
            implementation("org.slf4j:slf4j-api")
            runtimeOnly("ch.qos.logback:logback-classic")

            implementation(libs.requirements)

            "errorprone"(libs.error.prone)
            "errorprone"(libs.nullaway)

            testRuntimeOnly("org.junit.platform:junit-platform-launcher")
            testImplementation("org.junit.jupiter:junit-jupiter")
            testImplementation("org.assertj:assertj-core")
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        // Fail on the warnings of Error Prone too.
        options.compilerArgs.add("-Werror")
        options.errorprone {
            // Enable all checks, including the ones disabled by default and the suggestions.
            allDisabledChecksAsWarnings = true
            allSuggestionsAsWarnings = true
            error("NullAway", "MissingOverride")
            // Crashes in IntelliJ: its javac file manager throws instead of returning null for missing platform classes.
            disable("BootclasspathShadowing")
            // Checks with findings in the code.
            disable(
                "AddNullMarkedToClass",
                "AssignmentExpression",
                "AvoidCommonTypeNames",
                "AvoidObjectArrays",
                "BooleanParameter",
                "CanIgnoreReturnValueSuggester",
                "CatchAndPrintStackTrace",
                "CheckedExceptionNotThrown",
                "ClassNamedLikeTypeParameter",
                "DefaultCharset",
                "DefaultLocale",
                "EffectivelyPrivate",
                "EmptyBlockTag",
                "EnumOrdinal",
                "FieldCanBeFinal",
                "IdentifierName",
                "ImmutableEnumChecker",
                "InconsistentOverloads",
                "InheritDoc",
                "InputStreamSlowMultibyteRead",
                "Interruption",
                "InvalidBlockTag",
                "JSpecifyUnrecognizedAnnotationLocation",
                "Java8ApiChecker",
                "MethodCanBeStatic",
                "MissingJavadoc",
                "MutablePublicArray",
                "NegativeBoolean",
                "NonFinalStaticField",
                "OperatorPrecedence",
                "PrivateConstructorForUtilityClass",
                "RedundantNullCheck",
                "RemoveUnusedImports",
                "SelfComparison",
                "ShortCircuitBoolean",
                "StatementSwitchToExpressionSwitch",
                "StringCaseLocaleUsage",
                "SystemOut",
                "ThreadJoinLoop",
                "TraditionalJavadocToMarkdown",
                "UngroupedOverloads",
                "UnnecessaryFinal",
                "UnnecessaryParentheses",
                "UnsynchronizedOverridesSynchronized",
                "UnusedException",
                "UnusedMethod",
                "UnusedVariable",
                "Var",
                "VarWithPrimitive",
                "WildcardImport",
                "YodaCondition"
            )
            option("NullAway:AnnotatedPackages", "de.heiden.c64dt")
            option("NullAway:JSpecifyMode", "true")
            // JAXB sets the mapped fields.
            option(
                "NullAway:ExcludedFieldAnnotations",
                "jakarta.xml.bind.annotation.XmlElement,jakarta.xml.bind.annotation.XmlValue"
            )
        }
    }

    tasks.withType<Javadoc> {
        (options as StandardJavadocDocletOptions).apply {
            // Declare custom tags so Javadoc doesn't warn about them.
            // Format: "tagname:locations:title". Location c: constructor, m: method.
            tags("require:cm:Preconditions")
        }
    }

    configure<PublishingExtension> {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])
                // Needed because otherwise the dependencies are only in the dependency management section of the pom.
                // So gradle users are missing the version in the dependencies section and fail to resolve the dependencies.
                versionMapping {
                    usage("java-runtime") {
                        fromResolutionResult()
                    }
                }
            }
        }
    }

    // tasks.named("build") { dependsOn("publishToMavenLocal") }

    tasks.test {
        useJUnitPlatform()

        finalizedBy(tasks.named("jacocoTestReport"))
    }

    tasks.named<JacocoReport>("jacocoTestReport") {
        dependsOn(tasks.test)
        reports {
            xml.required = true
            html.required = true
        }
    }
}
