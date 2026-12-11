plugins {
    id("pnamegen.java-conventions")
    `java-library`
}

dependencies {
    implementation(libs.kuromoji.ipadic)
    implementation(libs.slf4j.api)
}
