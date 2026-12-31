buildscript {
    repositories {
        google()
        mavenCentral()
    }

    // Align vulnerable transitive build-tool dependencies without adding them
    // to the application's runtime dependency graph.
    configurations.getByName("classpath").resolutionStrategy.force(
        "org.bouncycastle:bcprov-jdk18on:1.87",
        "org.bouncycastle:bcpkix-jdk18on:1.87",
        "org.bouncycastle:bcutil-jdk18on:1.87",
        "org.jdom:jdom2:2.0.6.1",
        "com.google.guava:guava:33.7.2-android",
        "org.bitbucket.b_c:jose4j:0.9.6",
        "org.apache.commons:commons-lang3:3.18.0",
        "org.apache.httpcomponents:httpclient:4.5.14",
        "org.apache.httpcomponents:httpmime:4.5.14",
        "org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21"
    )

    dependencies {
        classpath("com.android.tools.build:gradle:9.5.3")
    }
}

allprojects {
    // Apply the same patched versions to app, test, lint and other project
    // configurations, not only the root buildscript classpath.
    configurations.configureEach {
        resolutionStrategy.force(
            "org.bouncycastle:bcprov-jdk18on:1.87",
            "org.bouncycastle:bcpkix-jdk18on:1.87",
            "org.bouncycastle:bcutil-jdk18on:1.87",
            "org.jdom:jdom2:2.0.6.1",
            "com.google.guava:guava:33.7.2-jre",
            "org.bitbucket.b_c:jose4j:0.9.6",
            "org.apache.commons:commons-lang3:3.18.0",
            "org.apache.httpcomponents:httpclient:4.5.14",
            "org.apache.httpcomponents:httpmime:4.5.14"
        )
    }
}
