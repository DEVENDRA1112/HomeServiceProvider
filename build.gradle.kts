// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    //id("com.android.application") version "8.5.0" apply false
   // id("org.jetbrains.kotlin.android") version "2.1.0" apply false  // Update to 2.1.0
 id("com.google.gms.google-services") version "4.4.2" apply false
    // id("kotlin-parcelize") version "1.9.20" apply false
}