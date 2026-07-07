# Cum obții fișierul APK (fără să instalezi Android Studio)

Am adăugat un workflow GitHub Actions (`.github/workflows/build-apk.yml`) care
compilează automat APK-ul de fiecare dată când urci codul pe GitHub.

## Pași

1. **Creează un cont GitHub** (dacă nu ai deja): https://github.com/join

2. **Creează un repository nou**:
   - Apasă butonul verde „New" pe github.com.
   - Dă-i un nume, ex: `bilete-moldova-moscova`.
   - Lasă-l „Public" sau „Private" (oricare merge).
   - NU bifa „Add a README" (avem deja unul).
   - Apasă „Create repository".

3. **Urcă fișierele proiectului**:
   - Pe pagina noului repository, apasă „uploading an existing file".
   - Dezarhivează `BiletMoldovaMoscova.zip` pe calculatorul tău.
   - Trage tot conținutul folderului `BiletMoldovaMoscova` (inclusiv folderul
     ascuns `.github`) în zona de upload de pe GitHub.
     ⚠️ Dacă interfața web nu îți lasă să urci folderul `.github` (ascuns),
     folosește în schimb comenzile de mai jos, din Terminal/Command Prompt,
     după ce ai instalat [Git](https://git-scm.com/downloads):

     ```
     cd calea/catre/BiletMoldovaMoscova
     git init
     git add .
     git commit -m "Prima versiune"
     git branch -M main
     git remote add origin https://github.com/NUMELE_TAU/bilete-moldova-moscova.git
     git push -u origin main
     ```

4. **Urmărește build-ul**:
   - Pe pagina repository-ului, mergi la tab-ul „Actions".
   - Vei vedea un build numit „Build APK" rulând (durează 2-4 minute).

5. **Descarcă APK-ul**:
   - După ce build-ul se termină cu ✅ verde, dă click pe el.
   - Derulează jos la secțiunea „Artifacts".
   - Descarcă `BiletMoldovaMoscova-debug-apk` (e un fișier .zip care conține
     `app-debug.apk` în interior).

6. **Instalează APK-ul pe telefon**:
   - Trimite fișierul `app-debug.apk` pe telefonul Android (prin USB, email,
     Google Drive, etc.).
   - Deschide-l pe telefon. Dacă apare un avertisment „instalare din surse
     necunoscute", acceptă-l pentru acest fișier (e normal pentru un APK care
     nu vine din Google Play).
   - Aplicația se instalează și poate fi folosită.

## Observație
Acesta este un APK de tip „debug" (bun pentru testare și folosire personală).
Pentru publicare pe Google Play e nevoie de o versiune „release", semnată cu
o cheie proprie — spune-mi dacă ajungi la acest pas și te ajut cu semnarea.
