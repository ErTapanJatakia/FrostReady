buildscript {
    repositories {
        google()
        mavenCentral()
    }

    // Keep the Android build-tool classpath on patched transitive dependencies.
    // These constraints apply to AGP/KGP build-time dependencies, not app runtime APIs.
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
        "org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0"
    )

    dependencies {
        classpath("com.android.tools.build:gradle:9.6.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}
