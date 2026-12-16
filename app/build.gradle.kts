import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.net.URI
import java.util.zip.ZipFile
import java.security.MessageDigest
import groovy.json.JsonSlurper

plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}
android {
    namespace = "com.playereden.gridmates.gridhunt"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.playereden.gridmates.gridhunt"
        minSdk = 26
        targetSdk = 35
        // GH Actions run numbers increase for each CI build: versionCode must
        // rise for Android to allow upgrades without uninstalling.
        versionCode = 10000 + (System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0)
        versionName = "0.3.0-gh02c"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // A deliberately PUBLIC, disposable debug-only key. NEVER use this for release
    // or sensitive apps. QA package has no network/location permissions.
    signingConfigs {
        create("publicQa") {
            storeFile = file("../.github/qa-signing/gridhunt-public-qa.p12")
            storePassword = "gridhunt-qa-public"
            keyAlias = "gridhunt-qa"
            keyPassword = "gridhunt-qa-public"
            storeType = "pkcs12"
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa.${System.getenv("GITHUB_RUN_NUMBER") ?: "local"}"
            signingConfig = signingConfigs.getByName("publicQa")
        }
        release { isMinifyEnabled = false }
        create("beta") {
            initWith(getByName("release"))
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta.${System.getenv("GITHUB_RUN_NUMBER") ?: "local"}"
            matchingFallbacks += listOf("release")
            // Intentionally unsigned: sign the reviewed APK in a separate trusted workflow.
            signingConfig = null
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
dependencies {
    implementation(project(":core"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.04.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}


// Reproducible shared startup assets: pinned upstream commits, exact SHA-256.
// Runtime is entirely offline. Cached verified files permit subsequent offline builds.
val startupManifest = rootProject.file("branding/startup-v1.json")
val startupRes = layout.buildDirectory.dir("generated/startupBranding/res")
val prepareStartupBranding by tasks.registering {
    inputs.file(startupManifest)
    outputs.dir(startupRes)
    doLast {
        val manifest = JsonSlurper().parse(startupManifest) as Map<*, *>
        val assets = manifest["assets"] as List<*>
        val dest = startupRes.get().dir("drawable-nodpi").asFile
        dest.mkdirs()
        fun digest(bytes: ByteArray) = MessageDigest.getInstance("SHA-256")
            .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
        assets.forEach { item ->
            val asset = item as Map<*, *>
            val name = asset["file"] as String
            val hash = asset["sha256"] as String
            val count = (asset["bytes"] as Number).toInt()
            require(name.matches(Regex("[a-z0-9_]+\\.png")))
            val target = dest.resolve(name)
            fun valid(bytes: ByteArray) = bytes.size == count && digest(bytes) == hash
            if (!target.isFile || !valid(target.readBytes())) {
                check(!gradle.startParameter.isOffline) { "Missing verified startup asset: $name" }
                val connection = URI(asset["url"] as String).toURL().openConnection().apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                }
                val bytes = connection.getInputStream().use { it.readNBytes(count + 1) }
                check(valid(bytes)) { "Startup asset checksum mismatch: $name" }
                target.writeBytes(bytes)
            }
            check(valid(target.readBytes())) { "Startup asset verification failed: $name" }
            println("Verified startup artwork: $name $hash")
        }
    }
}
// Register generated resources with the normal Android resource merge.
android.sourceSets.getByName("main").res.srcDir(startupRes)
tasks.named("preBuild").configure { dependsOn(prepareStartupBranding) }


// Owner-local, integrity-pinned soundtrack; source QA never imports private bytes.
val soundtrackManifest = rootProject.file("distribution/tabletop-soundtrack-v1.json")
val soundtrackZip = providers.gradleProperty("gridhuntSoundtrackZip")
val sourceValidationOnly = providers.gradleProperty("gridhuntSourceValidationOnly").map { it == "true" }.orElse(false)
val soundtrackAssets = layout.buildDirectory.dir("generated/tabletopSoundtrack/assets")
val prepareTabletopSoundtrack = tasks.register("prepareTabletopSoundtrack") {
    inputs.file(soundtrackManifest)
    inputs.files(soundtrackZip.map { listOf(rootProject.file(it)) }.orElse(emptyList<java.io.File>()))
    inputs.property("archiveProvided", soundtrackZip.isPresent)
    inputs.property("sourceValidationOnly", sourceValidationOnly)
    outputs.dir(soundtrackAssets)
    outputs.upToDateWhen { false }
    outputs.doNotCacheIf("Private audio must not enter shared caches") { true }
    doLast {
        val output = soundtrackAssets.get().asFile
        check(!output.exists() || output.deleteRecursively())
        check(output.mkdirs() || output.isDirectory)
        check(!(sourceValidationOnly.get() && soundtrackZip.isPresent)) { "Source-only build cannot import soundtrack" }
        val path = soundtrackZip.orNull ?: return@doLast
        check(System.getenv("CI").isNullOrBlank() && System.getenv("GITHUB_ACTIONS").isNullOrBlank()) {
            "Private soundtrack import requires a local owner build"
        }
        val manifest = JsonSlurper().parse(soundtrackManifest) as Map<*, *>
        check((manifest["schema"] as Number).toInt() == 1 && manifest["apkDirectory"] == "assets/soundtrack/")
        val receipt = manifest["archive"] as Map<*, *>
        val tracks = (manifest["tracks"] as List<*>).map { it as Map<*, *> }
        val pins = tracks.associate { (it["file"] as String) to (it["sha256"] as String) }
        val expected = (1..6).map { "tabletop_0$it.m4a" }.toSet()
        check(tracks.size == 6 && pins.keys == expected && pins.values.all { it.matches(Regex("[0-9a-f]{64}")) })
        fun hash(bytes: ByteArray) = MessageDigest.getInstance("SHA-256")
            .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 255) }
        val archive = rootProject.file(path)
        check(archive.isFile && archive.length() == (receipt["bytes"] as Number).toLong()) { "Soundtrack archive missing or wrong size" }
        check(hash(archive.readBytes()) == receipt["sha256"]) { "Soundtrack archive checksum mismatch" }
        val verified = mutableMapOf<String, ByteArray>()
        ZipFile(archive).use { zip ->
            val entries = zip.entries().toList()
            // Canonical runtime ZIP also contains the conversion recipe and receipt.
            // The pinned whole-archive hash covers those files; never package them.
            val archiveMembers = expected + setOf("prepare.py", "receipt.json")
            check(entries.size == archiveMembers.size && entries.map { it.name }.toSet() == archiveMembers && entries.none { it.isDirectory }) {
                "Missing, duplicate or unexpected soundtrack archive members"
            }
            entries.filter { it.name in expected }.forEach { entry ->
                val bytes = zip.getInputStream(entry).use { it.readNBytes(16 * 1024 * 1024 + 1) }
                check(bytes.size <= 16 * 1024 * 1024 && hash(bytes) == pins[entry.name]) {
                    "Soundtrack member integrity mismatch: " + entry.name
                }
                verified[entry.name] = bytes
            }
        }
        val folder = output.resolve("soundtrack")
        check(folder.mkdirs())
        verified.forEach { (name, bytes) -> folder.resolve(name).writeBytes(bytes) }
    }
}
val requireDistributionSoundtrack = tasks.register("requireDistributionSoundtrack") {
    dependsOn(prepareTabletopSoundtrack)
    doLast {
        check(soundtrackZip.isPresent || sourceValidationOnly.get()) {
            "Beta and release require verified soundtrack or explicit source-only validation"
        }
    }
}
android.sourceSets.getByName("main").assets.srcDir(soundtrackAssets)
android.androidResources.noCompress += "m4a"
tasks.named("preBuild").configure { dependsOn(prepareTabletopSoundtrack) }
tasks.matching { it.name in setOf("preBetaBuild", "preReleaseBuild") }.configureEach {
    dependsOn(requireDistributionSoundtrack)
}


// GH-V66-M: pinned, offline expanded woodland runtime artwork.
val woodlandArchive = rootProject.file("artwork/transport/GridHunt-Woodland-Runtime-v1.zip")
val woodlandRes = layout.buildDirectory.dir("generated/expandedWoodland/res")
val prepareExpandedWoodland by tasks.registering {
    inputs.file(woodlandArchive)
    outputs.dir(woodlandRes)
    doLast {
        val expected = setOf("forked_oak", "stone_arch", "wooden_bridge", "reed_pool",
            "survey_cabin", "fallen_log", "fern_patch", "stone_cairn", "lookout",
            "trail_shelter", "round_pond", "split_boulder", "wildflower_bank",
            "trail_gate", "hollow_stump", "water_wheel")
            .map { "runtime/gh_search_$it.png" }.toSet()
        check(woodlandArchive.length() == 1399300L) { "Woodland archive size mismatch" }
        val hash = MessageDigest.getInstance("SHA-256").digest(woodlandArchive.readBytes())
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        check(hash == "2e72921fa604b28fe34d8d28346c4e5c1a3f51c33f94669bb76fe80b3fd08739") {
            "Woodland archive checksum mismatch"
        }
        val verified = mutableMapOf<String, ByteArray>()
        ZipFile(woodlandArchive).use { zip ->
            val entries = zip.entries().toList()
            val manifestName = "runtime/manifest.json"
            val inventory = expected + manifestName
            check(entries.size == inventory.size && entries.map { it.name }.toSet() == inventory &&
                entries.none { it.isDirectory }) { "Unexpected woodland archive inventory" }
            val manifestBytes = zip.getInputStream(zip.getEntry(manifestName)).use { it.readNBytes(65537) }
            check(manifestBytes.size <= 65536) { "Woodland manifest too large" }
            val records = (JsonSlurper().parseText(manifestBytes.toString(Charsets.UTF_8)) as List<*>)
                .map { it as Map<*, *> }
            val pins = records.associate { "runtime/" + (it["file"] as String) to (it["sha256"] as String) }
            check(records.size == expected.size && pins.keys == expected &&
                pins.values.all { it.matches(Regex("[0-9a-f]{64}")) }) { "Invalid woodland manifest" }
            entries.filter { it.name in expected }.forEach { entry ->
                val bytes = zip.getInputStream(entry).use { it.readNBytes(512 * 1024 + 1) }
                check(bytes.size in 33..(512 * 1024)) { "Invalid woodland sprite size" }
                val signature = byteArrayOf(0x89.toByte(), 80, 78, 71, 13, 10, 26, 10)
                check(bytes.copyOfRange(0, 8).contentEquals(signature))
                val header = ByteBuffer.wrap(bytes)
                check(header.getInt(8) == 13 && header.getInt(12) == 0x49484452 &&
                    header.getInt(16) == 256 && header.getInt(20) == 256 &&
                    bytes[24].toInt() == 8 && bytes[25].toInt() == 6) {
                    "Expected 256x256 RGBA PNG: " + entry.name
                }
                val memberHash = MessageDigest.getInstance("SHA-256").digest(bytes)
                    .joinToString("") { "%02x".format(it.toInt() and 255) }
                check(memberHash == pins[entry.name]) { "Woodland sprite checksum mismatch: " + entry.name }
                verified[entry.name.substringAfterLast('/')] = bytes
            }
        }
        val output = woodlandRes.get().asFile
        check(!output.exists() || output.deleteRecursively())
        val dest = output.resolve("drawable-nodpi")
        check(dest.mkdirs())
        verified.forEach { (name, bytes) -> dest.resolve(name).writeBytes(bytes) }
        println("Verified expanded woodland: " + verified.size + " sprites; SHA-256 " + hash)
    }
}
android.sourceSets.getByName("main").res.srcDir(woodlandRes)
tasks.named("preBuild").configure { dependsOn(prepareExpandedWoodland) }


// GH-V68-L: offline, integrity-pinned decorative vegetation resources.
// Candidate artwork is packaged for development; visual acceptance remains separate.
val vegetationArchive = rootProject.file("artwork/transport/GH-V68-vegetation-candidates.zip")
val vegetationPins = rootProject.file("docs/vision/GH_V68_VEGETATION_PINS.json")
val vegetationRes = layout.buildDirectory.dir("generated/vegetation/res")
val prepareVegetation by tasks.registering {
    inputs.files(vegetationArchive, vegetationPins)
    outputs.dir(vegetationRes)
    doLast {
        fun hash(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        val receipt = JsonSlurper().parse(vegetationPins) as Map<*, *>
        check(vegetationArchive.length() == (receipt["archive_bytes"] as Number).toLong())
        check(hash(vegetationArchive.readBytes()) == receipt["archive_sha256"])
        val records = (receipt["candidates"] as List<*>).map { it as Map<*, *> }
        val pins = records.associate { (it["name"] as String) to (it["sha256"] as String) }
        val names = setOf("fern_cluster", "young_pine", "mature_pine", "mature_oak",
            "flowering_shrub", "ground_flowers", "young_oak", "autumn_broadleaf", "berry_shrub")
            .map { "$it.png" }.toSet()
        check(records.size == 9 && pins.keys == names)
        val verified = mutableMapOf<String, ByteArray>()
        ZipFile(vegetationArchive).use { zip ->
            val entries = zip.entries().toList()
            check(entries.size <= 20 && entries.all { it.size in 0..(1024L * 1024L) })
            check(entries.sumOf { it.size } <= 8L * 1024L * 1024L)
            val files = entries.filterNot { it.isDirectory }
            val basenames = files.map { it.name.substringAfterLast('/') }
            check(basenames.size == 10 && basenames.toSet() == names + "manifest.json")
            check(entries.all { !it.name.startsWith("/") && !it.name.contains(92.toChar()) &&
                ".." !in it.name.split('/') })
            val manifestEntry = files.single { it.name.substringAfterLast('/') == "manifest.json" }
            val raw = zip.getInputStream(manifestEntry).use { it.readNBytes(65537) }
            check(raw.size <= 65536)
            val manifest = JsonSlurper().parseText(raw.toString(Charsets.UTF_8)) as Map<*, *>
            val assets = (manifest["assets"] as List<*>).map { it as Map<*, *> }
            check(assets.size == 9 && assets.associate {
                (it["file"] as String) to (it["sha256"] as String)
            } == pins)
            files.filter { it != manifestEntry }.forEach { entry ->
                val name = entry.name.substringAfterLast('/')
                val bytes = zip.getInputStream(entry).use { it.readNBytes(1024 * 1024 + 1) }
                check(bytes.size in 33..(1024 * 1024) && hash(bytes) == pins[name])
                val signature = byteArrayOf(0x89.toByte(), 80, 78, 71, 13, 10, 26, 10)
                check(bytes.copyOfRange(0, 8).contentEquals(signature))
                val header = ByteBuffer.wrap(bytes)
                check(header.getInt(8) == 13 && header.getInt(12) == 0x49484452 &&
                    header.getInt(16) == 512 && header.getInt(20) == 512)
                verified["gh_veg_" + name] = bytes
            }
        }
        check(verified.size == 9)
        val output = vegetationRes.get().asFile
        check(!output.exists() || output.deleteRecursively())
        val dest = output.resolve("drawable-nodpi")
        check(dest.mkdirs())
        verified.forEach { (name, bytes) -> dest.resolve(name).writeBytes(bytes) }
        println("Verified vegetation resources: " + verified.size)
    }
}
android.sourceSets.getByName("main").res.srcDir(vegetationRes)
tasks.named("preBuild").configure { dependsOn(prepareVegetation) }


// GH-V68-N5: reproduce the verified top-down landmark archive offline.
// Environmental candidates remain staged until explicit renderer bindings.
val storybookParts = rootProject.fileTree("artwork/transport/gh-v68-n4") { include("part-*") }
val storybookRes = layout.buildDirectory.dir("generated/storybook/res")
val prepareStorybookLandmarks by tasks.registering {
    inputs.files(storybookParts)
    outputs.dir(storybookRes)
    doLast {
        fun hash(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        val parts = storybookParts.files.sortedBy { it.name }
        check(parts.map { it.name } == (0 until 15).map { "part-" + it.toString().padStart(3, '0') })
        check(parts.sumOf { it.length() } == 5796054L)
        val raw = ByteArrayOutputStream().apply {
            parts.forEach { part -> part.inputStream().use { it.copyTo(this) } }
        }.toByteArray()
        check(hash(raw) == "7a12b6d737d3b761acb01f1a9a46b165da1b7dde316f1f7c03762cf293ea058c")
        val temporary = File.createTempFile("storybook-", ".zip", temporaryDir)
        try {
            temporary.writeBytes(raw)
            val verified = mutableMapOf<String, ByteArray>()
            ZipFile(temporary).use { zip ->
                val entries = zip.entries().toList()
                check(entries.size == 35 && entries.map { it.name }.toSet().size == 35)
                check(entries.all { !it.isDirectory && it.size in 0..(8L * 1024 * 1024) &&
                    !it.name.startsWith("/") && !it.name.contains(92.toChar()) && ".." !in it.name.split('/') })
                check(entries.sumOf { it.size } <= 8L * 1024 * 1024)
                val meta = zip.getInputStream(zip.getEntry("manifest.json")).use { it.readNBytes(262145) }
                check(meta.size <= 262144)
                val manifest = JsonSlurper().parseText(meta.toString(Charsets.UTF_8)) as Map<*, *>
                val assets = (manifest["assets"] as List<*>).map { it as Map<*, *> }
                val pins = assets.associate { (it["file"] as String) to (it["sha256"] as String) }
                check(assets.size == 31 && pins.size == 31)
                check(entries.map { it.name }.toSet() == pins.keys + setOf("manifest.json",
                    "processing_recipe.py", "review/landmarks-scale.png", "review/environment-scale.png"))
                for ((name, pin) in pins) {
                    check(name.matches(Regex("(environment|landmarks)/[a-z0-9_-]+[.]png")))
                    val bytes = zip.getInputStream(zip.getEntry(name)).use { it.readNBytes(1024 * 1024 + 1) }
                    check(bytes.size in 33..(1024 * 1024) && hash(bytes) == pin)
                    val header = ByteBuffer.wrap(bytes)
                    check(header.getInt(0) == 0x89504e47.toInt() && header.getInt(4) == 0x0d0a1a0a &&
                        header.getInt(8) == 13 && header.getInt(12) == 0x49484452 &&
                        header.getInt(16) == 512 && header.getInt(20) == 512)
                    if (name.startsWith("landmarks/") || name.startsWith("environment/")) {
                        val resource = (if (name.startsWith("environment/")) "gh_story_env_" else "gh_story_") + name.substringAfterLast('/').replace('-', '_')
                        check(verified.put(resource, bytes) == null)
                    }
                }
            }
            check(verified.size == 31)
            val output = storybookRes.get().asFile
            check(!output.exists() || output.deleteRecursively())
            val dest = output.resolve("drawable-nodpi")
            check(dest.mkdirs())
            verified.forEach { (name, bytes) -> dest.resolve(name).writeBytes(bytes) }
            println("Verified storybook landmark resources: " + verified.keys.sorted().joinToString())
        } finally {
            temporary.delete()
        }
    }
}
android.sourceSets.getByName("main").res.srcDir(storybookRes)
tasks.named("preBuild").configure { dependsOn(prepareStorybookLandmarks) }
