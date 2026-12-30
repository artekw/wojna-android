# Wojna

Gra karciana w wojnę na Androida (8.0 lub nowszy). Grasz przeciw komputerowi, w 2 lub 3 graczy. Działa offline, bez reklam, kont i uprawnień.

<img src="docs/wojna.webp" width="240" alt="Remis dwóch waletów i komunikat o wojnie"> <img src="docs/rozstrzygniecie.webp" width="240" alt="Wojna rozstrzygnięta, gracz bierze 7 kart">

## Jak grać

Dotknij talii, aby wyłożyć kartę, albo włącz **Auto** i ustaw tempo suwakiem. Partia przetrwa obrót ekranu, ale nie zamknięcie aplikacji.

## Zasady

- Talia 52 kart, od 2 do 10, potem W, D, K, A. Dwóch graczy dostaje po 26 kart, trzech po 17 (jedna karta jest odłożona).
- Najwyższa karta bierze wszystko ze stołu.
- Remis o najwyższą kartę to wojna między remisującymi: każdy dokłada jedną kartę zakrytą i jedną odkrytą, aż do rozstrzygnięcia.
- Komu zabraknie kart w trakcie wojny, ten ją przegrywa. Gdy zabraknie wszystkim walczącym, stół bierze gracz, który ma jeszcze karty, a jeśli nikt nie ma, jest remis.
- Zdobyte karty wracają pod spód talii w losowej kolejności.

## Budowanie

Potrzebne są JDK 17 lub nowszy i Android SDK (platforma 36). Ustaw `ANDROID_HOME` albo otwórz projekt w Android Studio.

```sh
./gradlew assembleDebug       # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest   # test logiki gry
```

Logika gry jest w `Game.kt` (czysty Kotlin), rysowanie kart w `CardsView.kt`, a ekran w `MainActivity.kt`.

## Licencja

Kod jest na licencji [MIT](LICENSE). Licencja nie obejmuje grafik kart w `app/src/main/res/drawable-nodpi/` ani ich widoku na zrzutach w `docs/`.
