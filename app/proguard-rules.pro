# Keep PDFBox, ML Kit & AdMob classes during code shrinking
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn com.tom_roush.pdfbox.**
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.ads.** { *; }
