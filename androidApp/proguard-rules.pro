# Libraries ship their own R8 rules. Add here only what a release build shows to be missing.

# Keep line numbers, so that crash traces can be decoded with mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
