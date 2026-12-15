# Demon käsikirjoitus

Kaksi demoa, yhteensä noin 7 minuuttia 20 minuutin esityksestä.
Diat: `Dota2EsportsTracker-esitys.pptx`. Puhujan muistiinpanot ovat dioissa.

## Ennen esitystä (tee tämä 15 min ennen)

1. **Emulaattori käyntiin ja sovellus asennettuna**

   ```powershell
   gradlew.bat assembleDebug
   adb devices                     # odota että laite näkyy "device"-tilassa
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

2. **Tarkista että verkko toimii ja OpenDota vastaa**

   ```powershell
   $ProgressPreference='SilentlyContinue'
   (Invoke-RestMethod 'https://api.opendota.com/api/proMatches').Count    # pitäisi olla 100
   (Invoke-RestMethod 'https://api.opendota.com/api/live' | Where-Object { $_.league_id -ne 0 }).Count
   ```

   Jos live-pelien määrä on 0, **vaihda demon järjestystä**: näytä Live-välilehti vain
   nopeasti ja käytä tyhjän tilan esittelyyn ("jokainen näkymä käsittelee kolme tilaa").

3. **Suosikit valmiiksi.** Lisää suosikeiksi 2–3 joukkuetta, joista ainakin yksi
   pelaa juuri nyt (näet sen Live-välilehdeltä). Ilman tätä ilmoitusdemo ei toimi.

4. **Ilmoitusluvat myönnetty** ja Asetuksista ilmoitukset päällä.

5. **Android Studio auki**, `CLAUDE.md` avattuna välilehdelle ja Claude Code -ikkuna auki.
   Työpuu puhdas: `git status` ei saa näyttää keskeneräisiä muutoksia.

6. **Zoomaa emulaattorin ikkuna** niin isoksi että takarivi näkee tekstin.

---

## Demo 1: sovellus (dia 5, noin 4 min)

| # | Mitä teet | Mitä sanot |
| --- | --- | --- |
| 1 | Avaa sovellus, **Matches** | "Viimeisimmät ammattilaisottelut. Nämä eivät ole yksittäisiä pelejä vaan sarjoja: Bo3-merkintä oikealla ja 2–0 keskellä." |
| 2 | Avaa yksi **monen pelin sarja** | "Sarjan sisällä ovat yksittäiset pelit. Joukkueet vaihtavat puolta pelien välillä, joten voitot lasketaan joukkueen mukaan, ei kartan puolen mukaan." |
| 3 | Avaa **Game 1** | "Tässä ovat molemmat kokoonpanot: sankari, pelaaja, tapot, kuolemat, syötöt, kulta ja kokemus per minuutti ja net worth. Voittaja vihreällä." |
| 4 | Takaisin, **Live** | "Käynnissä olevat pelit. Näkymä päivittyy itsestään 30 sekunnin välein." |
| 5 | Paina **Watch** | "Linkki vie turnauksen Twitch-kanavalle. Se ei osoita yksittäiseen otteluun, eikä sovellus väitä niin." |
| 6 | **Favorites**, avaa joukkue | "Suosikit tallennetaan laitteelle. Joukkuenäkymä kertoo, montako peliä kukin on pelannut tälle joukkueelle ja milloin viimeksi. Otsikko on tarkoituksella 'Players OpenDota lists', koska lista ei ole virallinen kokoonpano." |
| 7 | **Settings**: ilmoitukset pois ja takaisin päälle | "Tämä peruuttaa ja ajastaa taustatyön uudelleen, jolloin se ajetaan heti. Normaalisti tarkistus tapahtuu 15 minuutin välein." |
| 8 | Odota ilmoitus, avaa se | "Ilmoitus avaa striimin suoraan." |

**Jos ilmoitus ei tule** (suosikkijoukkue ei pelaa juuri nyt): sano se suoraan ja
siirry eteenpäin. Ilmoituslogiikka on testattu yksikkötesteillä, ja sen voi todeta
logeista:

```powershell
adb logcat -d -s WM-WorkerWrapper | Select-String "TeamChangeWorker|MatchStartedWorker" | Select-Object -Last 5
```

**Jos verkko ei toimi:** näytä dian 3 ja dian 15 kuvakaappaukset ja kerro, että
sovellus näyttäisi virhetilan ja uudelleenyrityspainikkeen – se on yksi niistä
kolmesta tilasta, jotka jokainen näkymä käsittelee.

---

## Demo 2: työkalu (dia 9, noin 3 min)

| # | Mitä teet | Mitä sanot |
| --- | --- | --- |
| 1 | Näytä **CLAUDE.md** | "Tämä tiedosto luetaan jokaisen keskustelun alussa. Se määrittää kielen, tekniikat, askelkoon ja sen mitä ei saa tehdä. Tämä oli projektin tärkein yksittäinen tiedosto." |
| 2 | Vieritä kohtaan *Tech stack* ja *Data source* | "Tekniikat on lukittu tähän. Myös rajoitukset: ei omaa palvelinta, ei Liquipedian raapimista, eikä otteluaikataulua saa keksiä, koska OpenDotassa sellaista ei ole." |
| 3 | Anna Claude Codelle pieni pyyntö | Esimerkki, joka on turvallinen ja nopea: *"Lisää Live-näkymän tyhjään tilaan rivi, joka kertoo milloin lista viimeksi päivittyi."* |
| 4 | Näytä miten se suunnittelee ja muokkaa tiedostoa | "Huomatkaa että se kertoo mitä tekee ja miksi. Tämä oli ohjeessa: minä olen aloittelija, joten jokainen muutos pitää selittää." |
| 5 | Aja testit | `gradlew.bat testDebugUnitTest` – "94 testiä. Nämä ovat se turvaverkko, jonka takia uskalsin hyväksyä muutoksia nopeasti." |
| 6 | Näytä `git log --oneline -10` | "31 committia kuudessa päivässä. Jokainen on pieni ja toimiva askel." |

**Varasuunnitelma:** jos malli on hidas tai verkko pätkii, näytä valmis commit
`git show --stat 0008816` ja kerro mitä siinä tehtiin (suodatus, jolla pelit ilman
rekisteröityä joukkuetta jätetään pois listalta) – sama tarina ilman live-ajoa.

---

## Ajankäyttö

| Osa | Dia | Minuutit | Kumulatiivinen |
| --- | --- | --- | --- |
| Kansi ja sisältö | 1–2 | 1 | 1 |
| Sovellus ja tekniikka | 3–4 | 3 | 4 |
| **Demo: sovellus** | 5 | 4 | 8 |
| SonarQube | 6–8 | 4 | 12 |
| **Demo: työkalu** | 9 | 3 | 15 |
| Kehitystapa ja hinta | 10–11 | 2 | 17 |
| Opit | 12–13 | 2 | 19 |
| Yhteenveto ja kiitos | 14–15 | 1 | 20 |

Jos aika loppuu: dia 10 (kehitystapa) voi tiivistää yhteen lauseeseen, koska
samat asiat sanotaan dioissa 12 ja 13. Älä tiivistä diaa 8 – se on esityksen
tärkein väite.

## Todennäköiset kysymykset

**"Miksi et korjannut sitä SonarQuben löydöstä?"**
Korjaus on yksi attribuutti ja veisi minuutin. Jätin sen, jotta näytettävä analyysi
ja esitelty sovellus vastaavat toisiaan. Jos korjaisin, ajaisin analyysin uudelleen
ja luvut dioissa olisivat 0 haavoittuvuutta ja security rating A.

**"Paljonko tämä maksoi?"**
Minulle Claude Pro -tilauksen verran, 22,59 €. API-hinnoittelulla sama käyttö olisi
ollut 134,29 $. Suurin osa siitä on välimuistin lukemista: 96 % kaikista tokeneista.

**"Kuinka paljon koodista on tekoälyn kirjoittamaa?"**
Käytännössä kaikki, mutta jokainen muutos on käyty läpi ja hyväksytty, ja kaikki
dian 8 viat löysin itse käyttämällä sovellusta.

**"Miksi ei Hiltiä / miksi ei UI-testejä?"**
Yksi moduuli ei tarvitse riippuvuusinjektiokirjastoa, ja aika oli parempi käyttää
datan laatuongelmiin kuin UI-testeihin. Molemmat ovat tietoisia valintoja, ja ne on
kirjattu raporttimuistiinpanoihin.

**"Mikä olisi seuraava askel?"**
Sankaritilastot, testikattavuuden vienti SonarQubeen ja oikealla puhelimella
testaaminen. Ilmoitusten 15 minuutin viivettä ei voi poistaa ilman omaa palvelinta.
