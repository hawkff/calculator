-repackageclasses

# WorkManager creates input mergers by reflection, and widgets update through WorkManager.
# Without their constructor every widget stays on its loading screen in release builds.
-keep class * extends androidx.work.InputMerger { public <init>(); }

# Logger is for debug builds only, drop every call including Kotlin's $default bridges
-assumenosideeffects class xyz.serenitty.calculator.core.common.Logger {
    public final void w(...);
    public final void e(...);
    public static void w$default(...);
    public static void e$default(...);
}
