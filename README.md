# Gift guide flowchart for real men - system ekspercki w Droolsie

Projekt na laboratorium ze Sztucznej Inteligencji (PUT, sem. 5).
System regułowy, który na podstawie schematu *"A Man's Guide to Choosing the Perfect Holiday Gift"* pomaga facetowi wybrać prezent świąteczny dla taty, brata, żony, teściowej itd.

## Wymagania

- JDK 11
- Drools 7.46.0.Final (pobierany przez Mavena)
- Eclipse IDE for Java Developers 2022-06 lub nowszy (z wtyczką m2e, jest w nim domyślnie), projekt importowany jako projekt Maven

Testowane na: Temurin JDK 11.0.33, Drools 7.46.0.Final, Maven 3.9.9 (wrapper w projekcie).

## Uruchomienie

**Eclipse:**
1. `File -> Import -> Maven -> Existing Maven Projects` i wskazać folder projektu
2. uruchomić `GiftGuide.launch` (prawy przycisk -> Run As) albo klasę `prezenty.Main`

**Konsola:**
```
mvnw compile exec:java
```

Pliki DRL mają polskie znaki i są w UTF-8. Drools przy uruchamianiu z folderu `target/classes` czyta je w domyślnym kodowaniu JVM, dlatego program musi być uruchamiany z `-Dfile.encoding=UTF-8`. Jest to ustawione w `GiftGuide.launch` i w `.mvn/jvm.config`. Eclipse z projektem w UTF-8 też dodaje to sam.

## Struktura

```
src/main/java/prezenty/
    Main.java          - tworzy sesje Droolsa i okno, petla "od nowa"
    Okno.java          - GUI w Swingu (radio buttony, checkboxy, spinner)
    Komunikacja.java   - interfejs przez ktory reguly wolaja GUI (jak w Pet Store)
src/main/resources/prezenty/
    typy.drl           - deklaracje typow: TypPytania, Pytanie, Odpowiedz, OdpowiedzLiczbowa, Prezent
    dialog.drl         - przekazywanie pytan do GUI, pierwsze pytanie, wyswietlanie wyniku
    mezczyzna.drl      - galaz "Male" ze schematu
    kobieta.drl        - galaz "Female" ze schematu
```

## Jak to działa

- Wszystkie typy przedmiotowe są zadeklarowane w DRL (`declare`). Treści pytań, odpowiedzi i prezentów są tylko w regułach. Java jedynie wyświetla to, co dostanie.
- Reguła pytania wstawia fakt `Pytanie`, jeżeli w pamięci roboczej są odpowiednie fakty `Odpowiedz`, a odpowiedzi na to pytanie jeszcze nie ma. Np. pytanie *"Czy jest fanką Brewers?"* pojawia się tylko dla żony, dziewczyny i mamy, a pytanie o starsze/młodsze rodzeństwo jest wspólne dla brata i siostry.
- Reguły z `dialog.drl` przekazują `Pytanie` do GUI zależnie od typu (jednokrotny, wielokrotny, liczbowy) i wstawiają `Odpowiedz`. Przy pytaniu wielokrotnego wyboru powstaje kilka faktów `Odpowiedz`.
- Wnioski (`Prezent`) wstawiają tylko reguły. Nie ma żadnych gotowych faktów z prezentami ani `query`.
- W części `then` nie ma `if`. Wszystkie decyzje są w `when`.

Ciekawsze miejsca ze schematu:
- **mama, która nie interesuje się sportem**: pytanie wielokrotnego wyboru (checkboxy). Można dostać dwa wnioski naraz, np. Holiday 4-Pack i figurkę Bernie Brewer.
- **teściowa, "lepiej myśl dalej"**: przejście do tego samego pytania co przy mamie.
- **młodsza siostra, "ciągle to rozpamiętujesz?"**: na schemacie jest strzałka wstecz, więc reguła usuwa odpowiedzi i pytanie o rozpieszczanie pada jeszcze raz.
- **liczba krawatów taty**: odpowiedź liczbowa (`OdpowiedzLiczbowa`, `int`), progi sprawdzane w regułach (`wartosc > 75` itd.).

## Autorzy

- Hubert Chilczuk ([hubertchilczuk](https://github.com/hubertchilczuk))
- [Luk4s30](https://github.com/Luk4s30)
