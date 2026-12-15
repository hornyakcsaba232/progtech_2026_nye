🚗 Rush Hour – Java konzolos társasjáték
📖 A projektről

A projekt egy Java nyelven implementált, parancssorból futtatható Rush Hour NxM stratégiai játék.

A játék egy NxM méretű táblán játszódik, ahol a játékosok különböző hosszúságú járműveket mozgathatnak azok rögzített irányában. A cél a saját céljármű kijárathoz történő eljuttatása, miközben a többi jármű akadályozhatja a haladást.

A projekt a féléves Java programozási beadandó keretében készült.

🎮 Játékszabályok
A játék két résztvevővel játszható: egy humán és egy gépi játékossal.
A játéktér egy NxM méretű négyzetrács.
Mindkét játékos rendelkezik egy saját céljárművel (Hero Car).
A humán játékos céljárműve az A, a gépi játékosé a B jelölést kapja.
A játékot minden esetben a humán játékos kezdi.
A játékosok a körükben bármelyik járművet elmozdíthatják.
A járművek kizárólag a saját orientációjuknak megfelelő irányban mozgathatók.
Egy jármű egy lépésben több mezőt is csúszhat, amennyiben az út szabad.
A járművek nem fedhetik át egymást, nem ugorhatnak át más járműveket, és nem hagyhatják el a táblát.
A gépi játékos véletlenszerűen választ egy mozgatható járművet és egy lehetséges lépést.

Győzelmi feltétel: Az a játékos nyeri a játékot, aki sikeresen kivezeti saját céljárművét a hozzá tartozó kijáraton keresztül.

🛠️ Felhasznált technológiák
Technológia	Verzió / Leírás
Java	21
Maven	Projekt- és függőségkezelés
JUnit 5	Egységtesztelés
Mockito	Mock objektumok létrehozása teszteléshez
Logback	Naplózás
JaCoCo	Tesztlefedettség mérése
Checkstyle	Kódminőség és kódstílus ellenőrzése
Git	Verziókezelés
📋 Főbb funkciók
NxM méretű játéktábla kezelése.
Játékállás betöltése külső szövegfájlból.
Alapértelmezett pálya használata, ha nem található bemeneti fájl.
Járművek kezelése és mozgatása.
Lépések érvényességének ellenőrzése.
Humán játékos és véletlenszerűen lépő gépi játékos kezelése.
Játéktábla megjelenítése a parancssorban.
Játékállás mentése szövegfájlba.
Győzelmi feltétel ellenőrzése.
Játékosok nevének és győzelmeinek adatbázisban történő tárolása.
High Score táblázat megjelenítése.
Egységtesztek és kódlefedettség mérése.
🚀 Futtatás
Előfeltételek

A projekt futtatásához az alábbiak szükségesek:

Java Development Kit (JDK) 21
Apache Maven
Git
Projekt klónozása
bash
git clone <repository-url>
cd <project-folder>

Projekt fordítása és tesztelése
bash
mvn clean install


A parancs elvégzi a projekt tiszta fordítását, lefuttatja a teszteket, valamint elkészíti a futtatható JAR fájlt.

Alkalmazás futtatása

A létrehozott JAR fájl futtatása:

bash
java -jar target/<jar-file-name>.jar


A pontos JAR fájlnév a Maven konfigurációjától függ.

🧪 Tesztelés és kódlefedettség

A projekt egységtesztjei JUnit 5 és Mockito segítségével készülnek.

A tesztek célja a játék üzleti logikájának ellenőrzése, különös tekintettel:

A járművek mozgathatóságára.
Az érvénytelen lépések felismerésére.
A járművek ütközésének kezelésére.
A győzelmi feltételek ellenőrzésére.
A játékállapot megfelelő kezelésére.

A cél az üzleti logikát tartalmazó osztályok esetében legalább 80%-os tesztlefedettség elérése.

A tesztek futtatása:

bash
mvn test


A JaCoCo riport előállítása:

bash
mvn verify


A generált lefedettségi riport általában az alábbi helyen található:

text
target/site/jacoco/index.html

Projekt: Rush Hour NxM

A projekt oktatási célból, egyetemi beadandó keretében készült.
