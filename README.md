# Hit Particles (Fabric, klient, Minecraft 1.21.4)

Mod pokazuje particlesy wokół istoty, którą uderzasz. Działa tylko u Ciebie,
więc nie trzeba go mieć na serwerze.

## Budowanie
Wymagana Java 21 (JDK).

    ./gradlew build        (Windows: gradlew.bat build)

Gotowy plik: `build/libs/hitparticles-1.0.0.jar`.
Wrzuć go do folderu `mods` razem z Fabric Loaderem i Fabric API.

## Ustawienia
Po pierwszym uruchomieniu powstaje `config/hitparticles.properties`:
rodzaj particla, ich liczba, prędkość i minimalne naładowanie ataku.

## Inna wersja Minecrafta
Zmień liczby w `gradle.properties` na te z https://fabricmc.net/develop.
Od wersji 26.1 Minecraft nie ma mapowań Yarn, więc kod trzeba lekko przepisać
na oficjalne nazwy Mojanga.
