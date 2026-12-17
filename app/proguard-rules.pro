# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Hilt
-keep class dagger.hilt.** { *; }
-keep @dagger.hilt.android.HiltAndroidApp class *
-keep @dagger.hilt.android.AndroidEntryPoint class *
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# WorkManager + HiltWork
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters, ...);
}

# Vico
-keep class com.patrykandpatrick.vico.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Domain & Backup Models
-keep class com.nongnghiepviet.tranviet.domain.model.** { *; }
-keep class com.nongnghiepviet.tranviet.data.local.entity.** { *; }

