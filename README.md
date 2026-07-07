# Bilete Moldova ⇄ Moscova

Aplicație Android (Kotlin + Jetpack Compose) pentru rezervarea locurilor pe ruta
Chișinău → Moscova și retur.

## Ce face aplicația
- Alegi ruta (tur / retur).
- Alegi un loc liber dintr-o hartă de 20 de locuri (locurile ocupate devin gri).
- Completezi numele și numărul de telefon.
- La confirmare:
  - locul este marcat ocupat;
  - se deschide automat WhatsApp cu un mesaj deja completat, către numărul
    **078829181** (presupus Moldova → 373 78829181), conținând ruta, locul,
    numele și telefonul pasagerului.

## Important despre notificarea WhatsApp
WhatsApp nu permite unei aplicații obișnuite să trimită mesaje complet automat,
în tăcere. Metoda folosită aici (`wa.me/...`) deschide chatul cu mesajul deja
scris, dar utilizatorul trebuie să apese „Trimite”.

Dacă vrei trimitere 100% automată, fără nicio atingere din partea clientului,
soluția este integrarea **WhatsApp Business API** (prin Meta direct sau printr-un
furnizor precum Twilio), care necesită:
- un cont de business aprobat de Meta,
- un server/backend care cheamă API-ul la fiecare rezervare,
- costuri per mesaj trimis.

Pot adăuga această integrare dacă îmi confirmi că vrei să mergi pe acest drum
și îmi trimiți datele de cont (Twilio sau Meta Business).

## Cum deschizi și rulezi proiectul
1. Instalează [Android Studio](https://developer.android.com/studio).
2. Deschide folderul `BiletMoldovaMoscova` ca proiect existent
   ("Open an existing project").
3. Lasă Gradle să sincronizeze automat (poate cere actualizarea versiunilor
   de Kotlin/AGP — acceptă sugestiile Android Studio dacă apar).
4. Conectează un telefon Android (cu depanare USB activată) sau pornește un
   emulator, apoi apasă ▶ Run.

## Limitări actuale (versiune de bază)
- Locurile ocupate se resetează la închiderea aplicației (stare doar în
  memorie). Pentru păstrare permanentă, se poate adăuga o bază de date locală
  (Room) sau una online (Firebase Firestore), astfel încât toți clienții să
  vadă aceleași locuri ocupate în timp real.
- Nu există validare de format pentru numărul de telefon — se poate adăuga.
- Nu există sistem de plată online — se poate adăuga (card, MAIB, etc.).

Spune-mi dacă vrei oricare dintre aceste extinderi și le construiesc.
