# Release (store) builds are shrunk and obfuscated with R8. Libraries bring their own rules (Retrofit, OkHttp,
# kotlinx.serialization, Koin, Firebase, Usercentrics); these are the app's.

# Readable Crashlytics stack traces: keep file names and line numbers, hide the original source file name
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
