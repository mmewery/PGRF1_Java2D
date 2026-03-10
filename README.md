# PGRF1 Java2D Project
Tento projekt je jednoduchá edukativní aplikace v jazyce Java zaměřená na základní algoritmy 2D počítačové grafiky, vytvořená v rámci předmětu PGRF1.
Jedná se o interaktivní nástroj, který umožňuje uživateli pracovat s rastrovou grafikou na úrovni jednotlivých pixelů. Aplikace demonstruje implementaci klíčových algoritmů pro kreslení úseček, polygonů, ořezávání a vyplňování oblastí.

## Klíčové funkce
* **Rasterizace úseček**: Implementace triviálního algoritmu pro kreslení čar a algoritmu s lineární interpolací barev pro tvorbu barevných přechodů.
* **Kreslení geometrických tvarů**: Podpora pro vykreslování polygonů a obdélníků s možností interaktivní úpravy jejich vrcholů.
* **Vyplňování oblastí**: Implementace dvou hlavních přístupů – **Seed Fill** (semínkové vyplňování) a **Scanline** (řádkové vyplňování).
* **Vzory výplně**: Možnost vyplňovat tvary plnou barvou nebo šachovnicovým vzorem.
* **Ořezávání (Clipping)**: Algoritmus (Sutherland-Hodgman) pro ořezávání jednoho polygonu druhým konvexním polygonem.
* **Interaktivní ovládání**: Aplikace reaguje na vstup z myši a klávesové zkratky pro dynamické přepínání režimů.

## Použité technologie
* **Jazyk**: Java (JDK 24)
* **Knihovny**: Java Swing pro grafické uživatelské rozhraní
* **Zpracování obrazu**: `BufferedImage` pro přímou manipulaci s pixelovými daty

## Ovládání
Aplikace se ovládá pomocí následujících kláves:

* `L` / `P` / `R` / `K`: Přepínání režimů (Úsečka, Polygon, Obdélník, Ořezávač).
* `W` / `I`: Přepínání barevného režimu úseček (Bílá / Barevná interpolace).
* `F`: Přepínání algoritmu výplně (SeedFill / Scanline).
* `G`: Změna vzoru výplně (Plná barva / Šachovnice).
* `T`: Provedení ořezu polygonu ořezávačem.
* `C`: Vymazání celého plátna.
