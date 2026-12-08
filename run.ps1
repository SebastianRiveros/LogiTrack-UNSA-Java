javac -encoding UTF-8 -cp "lib/*" -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java --enable-native-access=ALL-UNNAMED -cp "bin;lib/*" com.unsa.logitrack.Main
