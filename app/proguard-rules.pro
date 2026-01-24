# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in SDK/tools/proguard/proguard-android.txt

# Keep accessibility service
-keep class com.tachibanayu24.brainprotector.service.BlockerAccessibilityService { *; }
