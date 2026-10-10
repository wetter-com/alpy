# The 3D map's page calls these methods by name through window.SkiNative (MapBridge): R8 must not remove or rename them.
-keepclassmembers class com.wetter.ski.feature.planner.map.MapBridge {
    @android.webkit.JavascriptInterface <methods>;
}

# Enum names are stored in SharedPreferences (demo clock, skill levels) and read back with valueOf().
-keepclassmembers enum com.wetter.ski.feature.planner.** {
    <fields>;
}
