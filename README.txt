Budowanie:
  1. Zainstaluj JDK 21 i Gradle (lub skopiuj gradle wrapper z szablonu Fabric).
  2. W folderze projektu: gradle wrapper && ./gradlew build
  3. Gotowy plik: build/libs/utilitymod-1.0.0.jar -> do folderu mods (Fabric Loader + Fabric API 1.21.4)

Klawisze (zmienisz w Opcje > Sterowanie > "Utility Mod"):
  Numpad 1 - NoPush
  Numpad 2 - NoPlaceDelay
  Numpad 3 - Tracers
  Numpad 4 - Nametags

Budowanie online (bez instalowania niczego):
  1. Załóż darmowe konto na github.com i utwórz nowe repozytorium.
  2. Wgraj do niego całą zawartość tego folderu (razem z ukrytym folderem .github).
  3. Zakładka "Actions" -> uruchomi się "build" -> po ~3-5 min pobierz artefakt "utilitymod-jar".
  4. Z zipa wyjmij utilitymod-1.0.0.jar i wrzuć do folderu mods.
