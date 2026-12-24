# Keep Room entities & DAOs
-keep class com.omnilink.app.data.local.db.** { *; }
-dontwarn androidx.room.**

# Keep ZXing core
-keep class com.google.zxing.** { *; }

# Keep domain models for reflection/serialization safety
-keep class com.omnilink.app.domain.model.** { *; }
