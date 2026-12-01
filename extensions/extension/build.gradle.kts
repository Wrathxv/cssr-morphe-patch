extension {
    name = "extensions/extension.mpe"
}
android {
    namespace = "app.cssr.extension"
    defaultConfig { minSdk = 26 }
}
dependencies {
    compileOnly("com.android.support:recyclerview-v7:28.0.0")
}
