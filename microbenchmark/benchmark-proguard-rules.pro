# ProGuard rules for Jetpack Microbenchmark
-dontobfuscate
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @androidx.benchmark.junit4.BenchmarkRule *;
}
