plugins {
    id("pnamegen.java-conventions")
    `java-library`
}

dependencies {
    implementation(libs.kuromoji.ipadic)
    implementation(libs.icu4j)
    implementation(libs.slf4j.api)
}
