# Keep line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# Mozilla GeckoView & JNI bridges
-keep class org.mozilla.gecko.** { *; }
-keep class org.mozilla.geckoview.** { *; }
-keep class org.mozilla.thirdparty.** { *; }
-dontwarn org.mozilla.**

# BouncyCastle (Argon2id + AES-256-GCM)
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**

# Eclipse JGit (HTTPS encrypted vault sync)
-keep class org.eclipse.jgit.** { *; }
-dontwarn org.eclipse.jgit.**
-dontwarn org.slf4j.**
-dontwarn com.jcraft.jzlib.**
-dontwarn org.ietf.jgss.**
-dontwarn java.lang.management.**
-dontwarn javax.naming.**
-dontwarn javax.security.**
-dontwarn java.beans.**
-dontwarn org.yaml.snakeyaml.**

# AndroidX WorkManager & Biometric
-keep class androidx.work.** { *; }
-keep class androidx.biometric.** { *; }
-keep class com.mrala.tabyou.ScheduledVaultSyncWorker { *; }

# Keep TabYou data classes & enum names used in persistence/reflection
-keepclassmembers class com.mrala.tabyou.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class com.mrala.tabyou.MainActivity { *; }
-keep class com.mrala.tabyou.WebAppActivity { *; }
-keep class com.mrala.tabyou.SecondaryBrowserActivity { *; }
-keep class com.mrala.tabyou.TabYouAutofillService { *; }
