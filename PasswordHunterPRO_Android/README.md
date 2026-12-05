# PasswordHunter PRO — projekt Android

Natywna aplikacja Android (Java): lokalny tester siły hasła, orientacyjna klasyfikacja hashy oraz test słownika wyłącznie dla własnego, zaszyfrowanego archiwum ZIP.

## APK
GitHub Actions buduje debug APK po pushu do `main`. Pobierz go w **Actions → Build PasswordHunter PRO → Build → Artifacts**.

## Lokalnie
Otwórz folder `PasswordHunterPRO_Android` w Android Studio i uruchom **Build → Build APK(s)**.

Moduł hashy tylko klasyfikuje prawdopodobny format; nie łamie hashy. Ocena siły hasła jest orientacyjna. Używaj odzyskiwania ZIP wyłącznie dla własnych plików.
