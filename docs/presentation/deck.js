/* Generates the course presentation for the Dota 2 Esports Tracker project. */
const pptxgen = require("pptxgenjs");
const {
  applyTheme,
} = require("C:/Users/eelir/.claude/skills/synced/1e08b6f4-5c03-4eaf-9057-5a2f69ab91c2_fc45723e-4cdf-4dc8-b605-7d87998f1712/pptx/scripts/apply_theme.js");

const IMG = "C:/Users/eelir/AndroidStudioProjects/Dota2EsportsTracker/docs/presentation/images/";
// Override with DECK_OUT when the real deck is open in PowerPoint and locked.
const OUT =
  process.env.DECK_OUT ||
  "C:/Users/eelir/AndroidStudioProjects/Dota2EsportsTracker/docs/presentation/Dota2EsportsTracker-esitys.pptx";

const THEME = {
  name: "Dota Night",
  headFontFace: "Arial",
  bodyFontFace: "Calibri",
  colors: {
    dk1: "EEF2F5", // primary text, light on a dark deck
    lt1: "0B0E11", // slide background, the app's night colour
    dk2: "9FB0BC", // muted text
    lt2: "161B21", // card surface
    accent1: "FF7A62", // Dire red, the dominant accent
    accent2: "A9CB5A", // Radiant green, used for good numbers
    accent3: "7CC8DC", // stream cyan
    accent4: "1C242B", // raised surface
    accent5: "E3B23C", // gold, used for money
    accent6: "6E7C89", // captions
    hlink: "7CC8DC",
    folHlink: "9FB0BC",
  },
};
const H = THEME.colors;

const pres = new pptxgen();
pres.layout = "LAYOUT_WIDE"; // 13.3 x 7.5 inches
const C = pres.SchemeColor;

pres.theme = { headFontFace: THEME.headFontFace, bodyFontFace: THEME.bodyFontFace };
pres.author = "Eeli Räsänen";
pres.company = "Kurssiprojekti";
pres.title = "Dota 2 Esports Tracker";
pres.subject = "Kurssiesitys";

/* ---------------------------------------------------------------- layouts */

const FOOTER = [
  {
    text: {
      text: "Dota 2 Esports Tracker  ·  16.12.2026",
      options: {
        x: 0.7,
        y: 6.92,
        w: 6,
        h: 0.3,
        fontSize: 10,
        color: C.accent6,
        isTextBox: true,
        margin: 0,
      },
    },
  },
  {
    text: {
      text: "Data: OpenDota",
      options: {
        x: 9.0,
        y: 6.92,
        w: 3.0,
        h: 0.3,
        fontSize: 10,
        color: C.accent6,
        align: "right",
        isTextBox: true,
        margin: 0,
      },
    },
  },
];

pres.defineSlideMaster({
  title: "COVER",
  background: { color: C.background1 },
  objects: [
    {
      placeholder: {
        options: {
          name: "kicker",
          type: "body",
          x: 0.8,
          y: 1.45,
          w: 8.2,
          h: 0.4,
          fontSize: 14,
          bold: true,
          charSpacing: 3,
          color: C.accent1,
          margin: 0,
        },
        text: "",
      },
    },
    {
      placeholder: {
        options: {
          name: "title",
          type: "title",
          x: 0.8,
          y: 2.0,
          w: 8.6,
          h: 1.3,
          fontSize: 44,
          bold: true,
          color: C.text1,
          align: "left",
          margin: 0,
        },
        text: "",
      },
    },
    {
      placeholder: {
        options: {
          name: "body",
          type: "body",
          x: 0.8,
          y: 3.45,
          w: 8.2,
          h: 1.5,
          fontSize: 17,
          color: C.text2,
          margin: 0,
        },
        text: "",
      },
    },
    {
      placeholder: {
        options: {
          name: "meta",
          type: "body",
          x: 0.8,
          y: 5.9,
          w: 8.2,
          h: 0.5,
          fontSize: 13,
          color: C.accent6,
          margin: 0,
        },
        text: "",
      },
    },
  ],
});

pres.defineSlideMaster({
  title: "SECTION",
  background: { color: C.background1 },
  objects: [
    {
      placeholder: {
        options: {
          name: "kicker",
          type: "body",
          x: 0.9,
          y: 1.9,
          w: 8,
          h: 0.4,
          fontSize: 14,
          bold: true,
          charSpacing: 3,
          color: C.accent1,
          margin: 0,
        },
        text: "",
      },
    },
    {
      placeholder: {
        options: {
          name: "title",
          type: "title",
          x: 0.9,
          y: 2.45,
          w: 8.4,
          h: 1.1,
          fontSize: 40,
          bold: true,
          color: C.text1,
          align: "left",
          margin: 0,
        },
        text: "",
      },
    },
    {
      placeholder: {
        options: {
          name: "body",
          type: "body",
          x: 0.9,
          y: 3.8,
          w: 8.4,
          h: 2.3,
          fontSize: 15,
          color: C.text2,
          margin: 0,
        },
        text: "",
      },
    },
  ],
});

pres.defineSlideMaster({
  title: "CONTENT",
  background: { color: C.background1 },
  slideNumber: { x: 12.4, y: 6.92, w: 0.5, h: 0.3, fontSize: 10, color: C.accent6, align: "right" },
  objects: [
    {
      placeholder: {
        options: {
          name: "title",
          type: "title",
          x: 0.7,
          y: 0.45,
          w: 11.9,
          h: 0.7,
          fontSize: 32,
          bold: true,
          color: C.text1,
          align: "left",
          margin: 0,
        },
        text: "",
      },
    },
    ...FOOTER,
  ],
});

pres.defineSlideMaster({
  title: "CHART",
  background: { color: C.background1 },
  slideNumber: { x: 12.4, y: 6.92, w: 0.5, h: 0.3, fontSize: 10, color: C.accent6, align: "right" },
  objects: [
    {
      placeholder: {
        options: {
          name: "title",
          type: "title",
          x: 0.7,
          y: 0.45,
          w: 11.9,
          h: 0.7,
          fontSize: 32,
          bold: true,
          color: C.text1,
          align: "left",
          margin: 0,
        },
        text: "",
      },
    },
    {
      placeholder: {
        options: {
          name: "chart",
          type: "chart",
          x: 0.7,
          y: 1.5,
          w: 6.6,
          h: 4.9,
          color: C.text1,
        },
        text: "",
      },
    },
    ...FOOTER,
  ],
});

/* ---------------------------------------------------------------- helpers */

let cardSeq = 0;

/** A raised rounded surface, the deck's one repeated motif. */
function card(slide, x, y, w, h, fill) {
  cardSeq += 1;
  slide.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x,
    y,
    w,
    h,
    rectRadius: 0.08,
    fill: { color: fill || C.accent4 },
    line: { color: fill || C.accent4, width: 0 },
    objectName: "kortti" + cardSeq,
  });
}

/** A small label chip, the same motif at text size. */
function chip(slide, x, y, w, text, color) {
  cardSeq += 1;
  slide.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x,
    y,
    w,
    h: 0.42,
    rectRadius: 0.1,
    fill: { color: C.accent4 },
    line: { color: C.accent4, width: 0 },
    objectName: "merkki" + cardSeq,
  });
  slide.addText(text, {
    x,
    y,
    w,
    h: 0.42,
    fontSize: 12,
    bold: true,
    color: color || C.accent1,
    align: "center",
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
}

/** Big number plus caption, used for the statistics grids. */
function stat(slide, x, y, w, h, value, label, color) {
  card(slide, x, y, w, h);
  slide.addText(value, {
    x: x + 0.25,
    y: y + 0.18,
    w: w - 0.5,
    h: 0.8,
    fontSize: 40,
    bold: true,
    color: color || C.accent2,
    isTextBox: true,
    margin: 0,
    valign: "middle",
  });
  slide.addText(label, {
    x: x + 0.25,
    y: y + 1.0,
    w: w - 0.5,
    h: h - 1.12,
    fontSize: 12,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
}

function body(slide, text, opts) {
  slide.addText(text, Object.assign({ isTextBox: true, margin: 0, color: C.text2, fontSize: 15 }, opts));
}

/* ------------------------------------------------------------- 1. kansi */

pres.addSection({ title: "Johdanto" });

let s = pres.addSlide({ masterName: "COVER", sectionTitle: "Johdanto" });
s.addText("KURSSIPROJEKTI  ·  VIBE CODING", { placeholder: "kicker" });
s.addText("Dota 2 Esports Tracker", { placeholder: "title" });
s.addText(
  "Android-sovellus ammattilais-Dotan seuraamiseen.\nRakennettu kahdessa viikossa tekoälyn kanssa, ensimmäinen Android-projektini.",
  { placeholder: "body" }
);
s.addText("Eeli Räsänen  ·  16.12.2026", { placeholder: "meta" });
s.addImage({ path: IMG + "matches.png", x: 10.1, y: 0.75, w: 2.43, h: 5.4, objectName: "kansikuva" });
s.addText("Ottelulista emulaattorissa", {
  x: 9.4,
  y: 6.3,
  w: 3.4,
  h: 0.3,
  fontSize: 10,
  color: C.accent6,
  align: "center",
  isTextBox: true,
  margin: 0,
});
s.addNotes(
  "Tervetuloa. Rakensin kahdessa viikossa Android-sovelluksen, joka seuraa ammattilais-Dotan otteluita ja " +
    "ilmoittaa kun oma suosikkijoukkue aloittaa pelin. En ollut tehnyt Androidia aiemmin. " +
    "Käyn läpi ensin mikä sovellus on, näytän sen, sitten SonarQuben tulokset, kehitystavan ja lopuksi opit."
);

/* ------------------------------------------------------------ 2. agenda */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Johdanto" });
s.addText("Sisältö", { placeholder: "title" });

const agenda = [
  ["1", "Sovellus ja sen tekniikka", "3 min", C.accent1],
  ["2", "Demo: sovellus", "4 min", C.accent3],
  ["3", "SonarQube-analyysi", "4 min", C.accent1],
  ["4", "Demo: työkalu ja kehitystapa", "5 min", C.accent3],
  ["5", "Opit ja kustannukset", "4 min", C.accent1],
];
agenda.forEach((row, i) => {
  const y = 1.5 + i * 1.02;
  card(s, 0.7, y, 11.9, 0.85);
  s.addText(row[0], {
    x: 1.0,
    y,
    w: 0.6,
    h: 0.85,
    fontSize: 26,
    bold: true,
    color: row[3],
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
  s.addText(row[1], {
    x: 1.8,
    y,
    w: 8.4,
    h: 0.85,
    fontSize: 18,
    color: C.text1,
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
  s.addText(row[2], {
    x: 10.4,
    y,
    w: 1.9,
    h: 0.85,
    fontSize: 14,
    color: C.accent6,
    align: "right",
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
});
body(s, "Yhteensä 20 minuuttia, josta noin seitsemän menee demoihin.", {
  x: 0.7,
  y: 6.5,
  w: 9,
  h: 0.35,
  fontSize: 13,
  color: C.accent6,
});
s.addNotes(
  "Kaksi demoa: ensin itse sovellus, myöhemmin työkalu eli Claude Code Android Studion sisällä. " +
    "Loput ovat lyhyitä dioja. Kysymykset mielellään lopussa, mutta demon aikana saa keskeyttää."
);

/* ----------------------------------------------------- 3. mitä sovellus */

pres.addSection({ title: "Sovellus" });

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sovellus" });
s.addText("Mitä sovellus tekee", { placeholder: "title" });

const features = [
  ["Pro matches", "Viimeisimmät ammattilaisottelut, ryhmiteltynä sarjoiksi: Bo1, Bo3 ja Bo5"],
  ["Match detail", "Yhden pelin molemmat kokoonpanot: sankarit, K/D/A, GPM, XPM ja net worth"],
  ["Live", "Juuri nyt pelattavat ottelut ja Watch-painike turnauksen striimiin"],
  ["Favorites", "Suosikkijoukkueet ja -pelaajat laitteelle tallennettuna, ne ohjaavat ilmoituksia"],
  ["Ilmoitukset", "Suosikkijoukkue aloitti pelin, tai suosikkipelaaja vaihtoi joukkuetta"],
];
features.forEach((f, i) => {
  const y = 1.5 + i * 1.0;
  chip(s, 0.7, y, 1.85, f[0]);
  s.addText(f[1], {
    x: 2.75,
    y: y - 0.02,
    w: 6.9,
    h: 0.5,
    fontSize: 14,
    color: C.text2,
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
});
body(
  s,
  "Ei omaa palvelinta, ei kirjautumista, ei mainoksia. Kaikki data tulee suoraan OpenDotan avoimesta " +
    "rajapinnasta, eikä se vaadi API-avainta.",
  { x: 0.7, y: 6.3, w: 9, h: 0.6, fontSize: 13, color: C.accent6 }
);
s.addImage({ path: IMG + "matchdetail.png", x: 10.1, y: 1.4, w: 2.25, h: 5.0, objectName: "ottelukuva" });
s.addNotes(
  "Lähtökohta oli oma tarve: ammattilais-Dotan ottelut ovat hajallaan eri sivustoilla, ja halusin puhelimeen " +
    "ilmoituksen kun seuraamani joukkue aloittaa pelin. Viisi näkymää, joista ilmoitukset ovat se varsinainen " +
    "ominaisuus. Oikealla ottelunäkymä: sankarit, tapot, kulta per minuutti ja net worth."
);

/* ------------------------------------------------------ 4. arkkitehtuuri */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sovellus" });
s.addText("Arkkitehtuuri ja tekniikka", { placeholder: "title" });

const flow = [
  ["OpenDota API", "Retrofit ja OkHttp"],
  ["Repository", "yhdistää rajapinnan ja Roomin"],
  ["ViewModel", "StateFlow"],
  ["Compose UI", "Material 3"],
];
flow.forEach((f, i) => {
  const x = 0.75 + i * 3.05;
  card(s, x, 1.45, 2.6, 1.15);
  s.addText(f[0], {
    x: x + 0.15,
    y: 1.58,
    w: 2.3,
    h: 0.4,
    fontSize: 15,
    bold: true,
    color: C.accent1,
    align: "center",
    isTextBox: true,
    margin: 0,
  });
  s.addText(f[1], {
    x: x + 0.1,
    y: 1.98,
    w: 2.4,
    h: 0.5,
    fontSize: 11,
    color: C.text2,
    align: "center",
    isTextBox: true,
    margin: 0,
  });
  if (i < 3) {
    s.addText("→", {
      x: x + 2.6,
      y: 1.45,
      w: 0.45,
      h: 1.15,
      fontSize: 20,
      bold: true,
      color: C.accent6,
      align: "center",
      valign: "middle",
      isTextBox: true,
      margin: 0,
    });
  }
});
body(s, "Tieto kulkee yhteen suuntaan. Composable ei koskaan kutsu rajapintaa tai tietokantaa suoraan.", {
  x: 0.75,
  y: 2.72,
  w: 11.8,
  h: 0.35,
  fontSize: 13,
  color: C.accent6,
});

const tech = [
  "Kotlin",
  "Jetpack Compose",
  "Material 3",
  "Navigation Compose",
  "Retrofit",
  "kotlinx.serialization",
  "Room",
  "DataStore",
  "WorkManager",
  "Coil",
];
tech.forEach((t, i) => {
  const col = i % 5;
  const row = Math.floor(i / 5);
  chip(s, 0.75 + col * 2.42, 3.35 + row * 0.62, 2.25, t, C.accent3);
});

const facts = [
  ["1", "moduuli"],
  ["64", "Kotlin-tiedostoa"],
  ["4 647", "analysoitua koodiriviä"],
  ["94", "yksikkötestiä"],
];
facts.forEach((f, i) => {
  const x = 0.75 + i * 3.05;
  card(s, x, 4.9, 2.85, 1.25);
  s.addText(f[0], {
    x: x + 0.2,
    y: 5.0,
    w: 2.45,
    h: 0.6,
    fontSize: 28,
    bold: true,
    color: C.accent2,
    isTextBox: true,
    margin: 0,
  });
  s.addText(f[1], {
    x: x + 0.2,
    y: 5.6,
    w: 2.45,
    h: 0.4,
    fontSize: 12,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
body(
  s,
  "Riippuvuudet ovat Gradlen version catalogissa. Hiltiä ei otettu käyttöön: riippuvuudet luodaan käsin " +
    "AppContainer-luokassa, mikä on aloittelijalle luettavampaa.",
  { x: 0.75, y: 6.35, w: 11.8, h: 0.4, fontSize: 13, color: C.accent6 }
);
s.addNotes(
  "MVVM ja yksisuuntainen tietovirta. Tämä oli yksi niistä asioista, jotka kirjoitin ohjetiedostoon heti alussa, " +
    "ja se piti koko projektin ajan. Hilt jätettiin pois tarkoituksella: yksi moduuli ei tarvitse " +
    "riippuvuusinjektiokirjastoa."
);

/* --------------------------------------------------------- 5. demo: app */

s = pres.addSlide({ masterName: "SECTION", sectionTitle: "Sovellus" });
s.addText("DEMO  ·  NOIN 4 MINUUTTIA", { placeholder: "kicker" });
s.addText("Sovellus emulaattorissa", { placeholder: "title" });
s.addText(
  [
    { text: "Ottelulista, sarja ja yhden pelin tiedot", options: { bullet: true, breakLine: true } },
    {
      text: "Live-näkymä ja Watch-painike, joka avaa turnauksen Twitch-kanavan",
      options: { bullet: true, breakLine: true },
    },
    {
      text: "Suosikit: joukkueen haku, joukkuenäkymä ja pelaajien viimeisin ottelu",
      options: { bullet: true, breakLine: true },
    },
    {
      text: "Asetukset: ilmoitukset pois ja takaisin päälle, jolloin taustatyö ajetaan heti",
      options: { bullet: true, breakLine: true },
    },
    { text: "Ilmoitus avaa striimin", options: { bullet: true } },
  ],
  { placeholder: "body", paraSpaceAfter: 8 }
);
s.addImage({ path: IMG + "favorites.png", x: 9.8, y: 1.0, w: 2.47, h: 5.5, objectName: "suosikkikuva" });
s.addNotes(
  "Demon järjestys on tässä. Jos verkko tai OpenDota reistailee, näytän samat näkymät kuvakaappauksista. " +
    "Muista näyttää myös tyhjä tila ja virhetila, koska jokainen näkymä käsittelee kolme tilaa: " +
    "lataus, virhe ja tyhjä tulos."
);

/* ------------------------------------------------------- 6. sonar luvut */

pres.addSection({ title: "SonarQube" });

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "SonarQube" });
s.addText("SonarQube: mitä analyysi kertoi", { placeholder: "title" });

const stats = [
  ["4 647", "analysoitua koodiriviä (ncloc)", C.accent3],
  ["0", "bugia", C.accent2],
  ["0", "code smelliä", C.accent2],
  ["0,0 %", "koodiduplikaatiota", C.accent2],
  ["1", "haavoittuvuus (MINOR)", C.accent1],
  ["0 min", "teknistä velkaa (SQALE)", C.accent2],
];
stats.forEach((st, i) => {
  const col = i % 3;
  const row = Math.floor(i / 3);
  stat(s, 0.7 + col * 4.07, 1.45 + row * 2.0, 3.76, 1.8, st[0], st[1], st[2]);
});

const ratings = [
  ["Reliability", "A", C.accent2],
  ["Maintainability", "A", C.accent2],
  ["Security", "B", C.accent1],
];
ratings.forEach((r, i) => {
  const x = 0.7 + i * 4.07;
  card(s, x, 5.5, 3.76, 0.8);
  s.addText(r[0], {
    x: x + 0.25,
    y: 5.5,
    w: 2.6,
    h: 0.8,
    fontSize: 14,
    color: C.text2,
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
  s.addText(r[1], {
    x: x + 2.85,
    y: 5.5,
    w: 0.66,
    h: 0.8,
    fontSize: 24,
    bold: true,
    color: r[2],
    align: "right",
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
});
body(
  s,
  "SonarCloud, analyysi 15.12.2026 revisiosta 0008816. Laatuporttia ei ollut määritelty, eikä testikattavuus " +
    "näy lainkaan: JaCoCo-raporttia ei lähetetty, vaikka testejä on 94.",
  { x: 0.7, y: 6.42, w: 11.9, h: 0.45, fontSize: 12, color: C.accent6 }
);
s.addNotes(
  "Nolla bugia, nolla code smelliä, nolla duplikaatiota ja nolla minuuttia teknistä velkaa. " +
    "Tämä näyttää liian hyvältä, ja seuraavat kaksi diaa kertovat miksi. " +
    "Huomatkaa myös, että kattavuusluku puuttuu kokonaan: testejä on 94, mutta en lähettänyt " +
    "kattavuusraporttia Sonariin, joten se ei tiedä niistä mitään."
);

/* ------------------------------------------------------ 7. sonar löydös */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "SonarQube" });
s.addText("Ainoa löydös: salaamaton liikenne", { placeholder: "title" });

card(s, 0.7, 1.45, 6.0, 2.75);
s.addText(
  [
    { text: "sääntö      ", options: { color: C.accent6 } },
    { text: "xml:S5332  (MINOR / LOW)\n", options: { color: C.accent1, bold: true } },
    { text: "tiedosto    ", options: { color: C.accent6 } },
    { text: "app/src/main/AndroidManifest.xml:9\n\n", options: { color: C.text1 } },
    { text: "viesti\n", options: { color: C.accent6 } },
    {
      text:
        '"usesCleartextTraffic" is implicitly enabled\n' +
        "for older Android versions. Make sure allowing\nclear-text traffic is safe here.",
      options: { color: C.text1 },
    },
  ],
  {
    x: 1.0,
    y: 1.7,
    w: 5.4,
    h: 2.3,
    fontSize: 12,
    fontFace: "Courier New",
    isTextBox: true,
    margin: 0,
    lineSpacingMultiple: 1.25,
  }
);

card(s, 0.7, 4.4, 6.0, 1.95);
s.addText("Korjaus olisi yksi attribuutti", {
  x: 1.0,
  y: 4.58,
  w: 5.4,
  h: 0.35,
  fontSize: 14,
  bold: true,
  color: C.accent2,
  isTextBox: true,
  margin: 0,
});
s.addText('android:usesCleartextTraffic="false"', {
  x: 1.0,
  y: 4.98,
  w: 5.4,
  h: 0.35,
  fontSize: 12,
  fontFace: "Courier New",
  color: C.text1,
  isTextBox: true,
  margin: 0,
});
s.addText("Jätin sen tekemättä, jotta nämä diat vastaavat sitä analyysia, joka projektista on oikeasti ajettu.", {
  x: 1.0,
  y: 5.45,
  w: 5.4,
  h: 0.7,
  fontSize: 12,
  color: C.text2,
  isTextBox: true,
  margin: 0,
});

const findingNotes = [
  [
    "Mitä se tarkoittaa",
    "minSdk on 26, ja Android 8 sallii salaamattoman HTTP-liikenteen oletuksena. API 28:sta alkaen Android estää sen itse.",
  ],
  [
    "Onko se ongelma",
    "Sovellus puhuu vain HTTPS:ää yhteen osoitteeseen, api.opendota.com. Käytännön riski on olematon.",
  ],
  [
    "Miksi se silti löytyi",
    "Sonar lukee manifestin, ei verkkoliikennettä. Se ei voi tietää, mihin sovellus oikeasti ottaa yhteyttä.",
  ],
  [
    "Mitä siitä oppi",
    "Löydös on oikea, vaikka riski on pieni: manifest ei sano aikeita ääneen. Tällaisesta hyvä analyysi huomauttaa.",
  ],
];
findingNotes.forEach((n, i) => {
  const y = 1.45 + i * 1.29;
  card(s, 7.0, y, 5.6, 1.12);
  s.addText(n[0], {
    x: 7.3,
    y: y + 0.1,
    w: 5.0,
    h: 0.3,
    fontSize: 13,
    bold: true,
    color: C.accent1,
    isTextBox: true,
    margin: 0,
  });
  s.addText(n[1], {
    x: 7.3,
    y: y + 0.42,
    w: 5.0,
    h: 0.62,
    fontSize: 11,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
s.addNotes(
  "Tämä on koko projektin ainoa Sonar-löydös. Se on matalan riskin löydös, mutta se on oikea löydös: " +
    "manifest ei kiellä salaamatonta liikennettä, vaikka sovellus ei sellaista käytä. " +
    "Korjaus on yksi attribuutti. Jätin sen tarkoituksella tekemättä, jotta näytettävä analyysi ja sovellus " +
    "vastaavat toisiaan."
);

/* ---------------------------------------------- 8. mitä sonar ei nähnyt */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "SonarQube" });
s.addText("Mitä staattinen analyysi ei nähnyt", { placeholder: "title" });

s.addText("Oikeasti löydetty vika", {
  x: 1.0,
  y: 1.28,
  w: 7.0,
  h: 0.3,
  fontSize: 12,
  bold: true,
  color: C.accent6,
  isTextBox: true,
  margin: 0,
});
s.addText("Miten se löytyi", {
  x: 8.4,
  y: 1.28,
  w: 3.9,
  h: 0.3,
  fontSize: 12,
  bold: true,
  color: C.accent6,
  isTextBox: true,
  margin: 0,
});

const realBugs = [
  ["Kaksi samanaikaista peliä samojen joukkueiden välillä", "Käyttäjä huomasi live-näkymässä"],
  ["Pelaaja näkyi joukkueessa, jonka jätti vuosia sitten", "Dota-tuntemus"],
  ["Valmentaja listattiin pelaajana", "Dota-tuntemus"],
  ['"No teams match" pelaajahaun tyhjässä tuloksessa', "Käyttäjä kokeili hakua"],
  ['"Ei yhtään pro-ottelua" vaikka pelejä oli', "Käyttäjä vertasi kahta näkymää"],
  ["fantasy_role ei ole pelipaikka 1–5", "Mittaus rajapinnasta"],
];
realBugs.forEach((b, i) => {
  const y = 1.66 + i * 0.68;
  card(s, 0.7, y, 11.9, 0.58);
  s.addText(b[0], {
    x: 1.0,
    y,
    w: 7.2,
    h: 0.58,
    fontSize: 14,
    color: C.text1,
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
  s.addText(b[1], {
    x: 8.4,
    y,
    w: 3.9,
    h: 0.58,
    fontSize: 13,
    color: C.accent3,
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
});

card(s, 0.7, 5.88, 11.9, 0.95, C.background2);
s.addText(
  [
    { text: "Nolla bugia ei tarkoita, ettei bugeja ole. ", options: { bold: true, color: C.accent1 } },
    {
      text:
        "SonarQube lukee koodia. Se ei lue dataa, eikä se tiedä Dotasta mitään. Jokainen oikea vika tässä " +
        "listassa löytyi sovellusta käyttämällä tai siksi, että tunnen pelin.",
      options: { color: C.text1 },
    },
  ],
  { x: 1.0, y: 6.02, w: 11.3, h: 0.68, fontSize: 14, isTextBox: true, margin: 0 }
);
s.addNotes(
  "Tämä on minusta esityksen tärkein dia. Sonar antoi puhtaat paperit, mutta nämä kuusi vikaa olivat " +
    "sovelluksessa. Yksi esimerkki: live-listalla näytti olevan kaksi samanaikaista peliä samojen joukkueiden " +
    "välillä, mikä on Dotassa mahdotonta. Syy oli OpenDotan päässä: se jättää päättyneet pelit live-listalle " +
    "kello pysähtyneenä. Korjaus oli ristiintarkistus valmiiden ottelujen listaa vasten. " +
    "Tällaista ei yksikään staattinen analysaattori löydä."
);

/* ------------------------------------------------------- 9. demo: tool */

pres.addSection({ title: "Kehitystapa" });

s = pres.addSlide({ masterName: "SECTION", sectionTitle: "Kehitystapa" });
s.addText("DEMO  ·  NOIN 3 MINUUTTIA", { placeholder: "kicker" });
s.addText("Työkalu: Claude Code", { placeholder: "title" });
s.addText(
  [
    {
      text: "CLAUDE.md: pysyvä ohje, joka luetaan jokaisen keskustelun alussa",
      options: { bullet: true, breakLine: true },
    },
    { text: "Pieni muutos pyynnöstä valmiiksi: suunnittelu, koodi ja testi", options: { bullet: true, breakLine: true } },
    { text: "Käännös ja yksikkötestit samasta ikkunasta", options: { bullet: true, breakLine: true } },
    { text: "Asennus emulaattoriin ja tarkistus oikeassa sovelluksessa", options: { bullet: true, breakLine: true } },
    { text: "Commit, jossa on selkeä viesti", options: { bullet: true } },
  ],
  {
    x: 0.9,
    y: 3.8,
    w: 7.1,
    h: 2.3,
    fontSize: 15,
    color: C.text2,
    isTextBox: true,
    margin: 0,
    paraSpaceAfter: 8,
  }
);

card(s, 8.3, 1.5, 4.3, 4.9);
s.addText("Ote CLAUDE.md-tiedostosta", {
  x: 8.6,
  y: 1.72,
  w: 3.7,
  h: 0.32,
  fontSize: 13,
  bold: true,
  color: C.accent1,
  isTextBox: true,
  margin: 0,
});
s.addText(
  "## How to work with me\n\n" +
    "- Reply to me in Finnish. Write\n" +
    "  code, identifiers, comments and\n" +
    "  commit messages in English.\n" +
    "- Work in small steps: one feature\n" +
    "  at a time.\n" +
    "- Before big changes, propose it\n" +
    "  and wait for my OK.\n" +
    "- Do not add libraries or tools\n" +
    "  that are not listed below\n" +
    "  without asking.\n" +
    "- Keep the project simple.",
  {
    x: 8.6,
    y: 2.2,
    w: 3.8,
    h: 3.9,
    fontSize: 10,
    fontFace: "Courier New",
    color: C.text1,
    isTextBox: true,
    margin: 0,
    lineSpacingMultiple: 1.25,
  }
);
s.addNotes(
  "Näytän tässä oikean työnkulun: miten pyyntö muuttuu muutokseksi, miten testit ajetaan ja miten muutos päätyy " +
    "committiin. Näytän myös CLAUDE.md:n, koska se on se tiedosto joka määräsi kaiken muun."
);

/* ----------------------------------------------------- 10. kehitystapa */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Kehitystapa" });
s.addText("Näin projekti tehtiin", { placeholder: "title" });

const steps = [
  [
    "Ohjetiedosto ensin",
    "CLAUDE.md määritti kielen, tekniikat, askelkoon ja sen mitä ei saa tehdä: ei omaa palvelinta, ei Liquipedian raapimista, ei keksittyä otteluaikataulua.",
  ],
  [
    "Yksi ominaisuus kerrallaan",
    "Jokainen askel päättyi samalla tavalla: käännös, testit, asennus emulaattoriin ja commit. 31 committia kuuden päivän aikana.",
  ],
  [
    "Kentät tarkistettiin oikeasta JSONista",
    "DTO-kenttiä ei arvattu. Jokainen kenttänimi haettiin oikeasta vastauksesta, ja puuttuvat kentät tehtiin nullable-tyyppisiksi.",
  ],
  [
    "Testit turvaverkkona",
    "94 yksikkötestiä: parsinta, sarjojen ryhmittely, muotoilu ja ilmoitusten tärkein kysymys eli onko tämä tapahtuma uusi.",
  ],
  [
    "Domain-tarkistus ihmiseltä",
    "Minä tunnen Dotan, malli ei. Valmentaja pelaajalistalla tai väärä turnausnimi on jotain, jonka vain ihminen huomaa.",
  ],
];
steps.forEach((st, i) => {
  const y = 1.38 + i * 1.02;
  card(s, 0.7, y, 11.9, 0.9);
  s.addText(String(i + 1), {
    x: 1.0,
    y,
    w: 0.5,
    h: 0.9,
    fontSize: 22,
    bold: true,
    color: C.accent1,
    valign: "middle",
    isTextBox: true,
    margin: 0,
  });
  s.addText(st[0], {
    x: 1.6,
    y: y + 0.09,
    w: 10.7,
    h: 0.34,
    fontSize: 15,
    bold: true,
    color: C.text1,
    isTextBox: true,
    margin: 0,
  });
  s.addText(st[1], {
    x: 1.6,
    y: y + 0.44,
    w: 10.7,
    h: 0.38,
    fontSize: 12,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
body(s, "Lopputulos: 31 committia  ·  6 päivää  ·  64 Kotlin-tiedostoa  ·  94 testiä  ·  ei kaatumisia", {
  x: 0.7,
  y: 6.52,
  w: 11.9,
  h: 0.35,
  fontSize: 13,
  color: C.accent6,
});
s.addNotes(
  "Nämä viisi asiaa erottivat toimivan projektin kaaoksesta. Erityisesti kohta yksi: ilman ohjetiedostoa " +
    "vastaukset ajautuivat koko ajan johonkin muuhun suuntaan. Kohta viisi on se, mitä ihminen tuo: " +
    "tekoäly ei tiedä, että Dotassa joukkueessa on viisi pelaajaa ja erikseen valmentajat."
);

/* --------------------------------------------------------- 11. tokenit */

s = pres.addSlide({ masterName: "CHART", sectionTitle: "Kehitystapa" });
s.addText("Tokenit ja hinta", { placeholder: "title" });

s.addChart(
  pres.ChartType.bar,
  [
    {
      name: "API-hinta",
      labels: ["10.12.", "11.12.", "14.12.", "15.12."],
      values: [2.1, 78.35, 27.28, 26.57],
    },
  ],
  {
    placeholder: "chart",
    barDir: "col",
    chartColors: [H.accent1],
    showTitle: true,
    title: "Päiväkohtainen hinta API-hinnoittelulla, USD",
    titleColor: H.dk2,
    titleFontFace: "+mn-lt",
    titleFontSize: 12,
    showLegend: false,
    showValue: true,
    dataLabelPosition: "outEnd",
    dataLabelColor: H.dk1,
    dataLabelFontFace: "+mn-lt",
    dataLabelFontSize: 11,
    dataLabelFormatCode: "0.00",
    catAxisLabelColor: H.dk2,
    catAxisLabelFontFace: "+mn-lt",
    catAxisLabelFontSize: 12,
    valAxisLabelColor: H.dk2,
    valAxisLabelFontFace: "+mn-lt",
    valAxisLabelFontSize: 10,
    valAxisMaxVal: 90,
    valGridLine: { color: "232C34", size: 1 },
    catGridLine: { style: "none" },
    barGapWidthPct: 70,
    plotArea: { fill: { color: H.lt1 } },
    chartArea: { fill: { color: H.lt1 } },
  }
);

const money = [
  ["207,7 M", "tokenia yhteensä", C.accent3],
  ["134,29 $", "jos tämä olisi maksettu API-hinnoittelulla", C.accent5],
  ["22,59 €", "todellinen kustannus: Claude Pro -tilaus", C.accent2],
];
money.forEach((m, i) => {
  const y = 1.5 + i * 1.3;
  card(s, 7.6, y, 5.0, 1.15);
  s.addText(m[0], {
    x: 7.9,
    y: y + 0.08,
    w: 4.4,
    h: 0.55,
    fontSize: 28,
    bold: true,
    color: m[2],
    isTextBox: true,
    margin: 0,
  });
  s.addText(m[1], {
    x: 7.9,
    y: y + 0.64,
    w: 4.4,
    h: 0.42,
    fontSize: 12,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
card(s, 7.6, 5.4, 5.0, 1.0);
s.addText(
  [
    { text: "Mihin tokenit menivät\n", options: { bold: true, color: C.accent1 } },
    {
      text: "Välimuistista luettua 199,6 M eli 96 %. Uutta syötettä vain 3 196 tokenia. Opus 133,04 $, Haiku 1,25 $.",
      options: { color: C.text2 },
    },
  ],
  { x: 7.9, y: 5.5, w: 4.4, h: 0.82, fontSize: 11, isTextBox: true, margin: 0 }
);
body(s, "Lähde: ccusage. Neljä työpäivää 10.–15.12.2026. Hinta syntyy keskustelun pituudesta, ei koodin määrästä.", {
  x: 0.7,
  y: 6.5,
  w: 11.9,
  h: 0.35,
  fontSize: 12,
  color: C.accent6,
});
s.addNotes(
  "Yksi päivä, 11. joulukuuta, maksoi yksinään 78 dollaria API-hinnoittelulla: se oli se päivä jona koko runko " +
    "rakennettiin. Mielenkiintoisin luku on välimuisti: 96 prosenttia kaikista tokeneista on saman kontekstin " +
    "lukemista uudelleen. Siksi hinta kasvaa keskustelun pituuden mukana, ei sen mukaan kuinka paljon koodia " +
    "syntyy. Minulle tämä maksoi Pro-tilauksen verran eli 22,59 euroa."
);

/* ------------------------------------------------------ 12. mikä toimi */

pres.addSection({ title: "Opit" });

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Opit" });
s.addText("Mikä toimi", { placeholder: "title" });

const worked = [
  [
    "Ohjetiedosto ratkaisi eniten",
    "CLAUDE.md on projektin tärkein tiedosto. Ilman sitä jokainen keskustelu alkoi alusta ja ajautui eri suuntaan. Sen kirjoittamiseen kannatti käyttää aikaa.",
  ],
  [
    "Pienet askeleet ja commitit",
    "Kun jokainen askel päättyi toimivaan ja commitattuun versioon, mikään virhe ei kaatanut koko projektia. Paluu edelliseen toimivaan tilaan oli aina mahdollinen.",
  ],
  [
    "Testit ennen luottamusta",
    "94 testiä kirjoitettiin niihin kohtiin, joissa virheen huomaa vaikeasti: parsinta ja ilmoitusten kaksoiskappaleet. Ne löysivät virheitä, joita en olisi itse huomannut.",
  ],
  [
    "Nopeus aloittelijana",
    "Kuudessa päivässä tyhjästä toimivaan sovellukseen, vaikka en ollut tehnyt Androidia aiemmin. Perinteisesti tämä olisi ollut monen viikon projekti.",
  ],
];
worked.forEach((w, i) => {
  const col = i % 2;
  const row = Math.floor(i / 2);
  const x = 0.7 + col * 6.1;
  const y = 1.55 + row * 2.4;
  card(s, x, y, 5.8, 2.1);
  s.addText(w[0], {
    x: x + 0.3,
    y: y + 0.22,
    w: 5.2,
    h: 0.42,
    fontSize: 17,
    bold: true,
    color: C.accent2,
    isTextBox: true,
    margin: 0,
  });
  s.addText(w[1], {
    x: x + 0.3,
    y: y + 0.74,
    w: 5.2,
    h: 1.2,
    fontSize: 13,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
s.addNotes(
  "Jos minun pitäisi antaa yksi neuvo, se olisi ohjetiedosto. Se sisälsi kielen, tekniikkavalinnat, askelkoon, " +
    "rajoitukset ja myös sen mitä ei saa tehdä. Toinen on commit-kuri: jokaisen askeleen jälkeen toimiva versio."
);

/* -------------------------------------------------------- 13. yllätti */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Opit" });
s.addText("Mikä yllätti", { placeholder: "title" });

const surprises = [
  [
    "Vaikeinta ei ollut koodi vaan data",
    "OpenDotassa on pelaajia joukkueissa, jotka he jättivät vuosia sitten, turnauksia väärillä nimillä ja päättyneitä pelejä live-listalla. Suuri osa työstä meni tämän kiertämiseen.",
  ],
  [
    "Tekoäly ei tunne pelialuetta",
    "Malli ei tiedä, että valmentaja ei ole pelaaja tai että joukkueessa on viisi pelaajaa. Juuri tämä tieto on se, mitä ihminen tuo projektiin.",
  ],
  [
    "Puhdas analyysi ei ole todiste",
    "A, A ja nolla minuuttia velkaa näyttävät hyvältä, mutta sovelluksessa oli samaan aikaan kuusi oikeaa vikaa. Analyysi mittaa koodin muotoa, ei sen oikeellisuutta.",
  ],
  [
    "Hinta ja hyöty",
    "API-hinnoittelulla 134 dollaria, todellisuudessa Pro-tilauksen 22,59 euroa. Kalleinta oli pitkä keskustelu, ei vaikea ongelma.",
  ],
];
surprises.forEach((w, i) => {
  const col = i % 2;
  const row = Math.floor(i / 2);
  const x = 0.7 + col * 6.1;
  const y = 1.55 + row * 2.4;
  card(s, x, y, 5.8, 2.1);
  s.addText(w[0], {
    x: x + 0.3,
    y: y + 0.22,
    w: 5.2,
    h: 0.42,
    fontSize: 17,
    bold: true,
    color: C.accent1,
    isTextBox: true,
    margin: 0,
  });
  s.addText(w[1], {
    x: x + 0.3,
    y: y + 0.74,
    w: 5.2,
    h: 1.2,
    fontSize: 13,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
s.addNotes(
  "Odotin, että vaikeinta olisi Androidin opettelu. Se ei ollut. Vaikeinta oli se, että avoin data on " +
    "epätarkkaa ja että sovelluksen pitää näyttää rehellisesti se mitä se tietää. Esimerkiksi joukkuenäkymässä " +
    "ei väitetä, että lista on ajantasainen kokoonpano: siinä näytetään montako peliä kukin on joukkueelle " +
    "pelannut ja milloin viimeksi."
);

/* ----------------------------------------------------- 14. yhteenveto */

s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Opit" });
s.addText("Yhteenveto ja rehelliset rajoitukset", { placeholder: "title" });

card(s, 0.7, 1.45, 5.8, 2.4);
s.addText("Valmistui", {
  x: 1.0,
  y: 1.62,
  w: 5.2,
  h: 0.4,
  fontSize: 17,
  bold: true,
  color: C.accent2,
  isTextBox: true,
  margin: 0,
});
s.addText(
  [
    { text: "Ottelulista, sarjat ja ottelun tiedot", options: { bullet: true, breakLine: true } },
    { text: "Live-näkymä ja striimilinkit", options: { bullet: true, breakLine: true } },
    { text: "Suosikit ja joukkuenäkymä", options: { bullet: true, breakLine: true } },
    { text: "Molemmat ilmoitustyypit ja asetukset", options: { bullet: true } },
  ],
  { x: 1.0, y: 2.08, w: 5.2, h: 1.6, fontSize: 13, color: C.text2, isTextBox: true, margin: 0, paraSpaceAfter: 5 }
);

card(s, 6.8, 1.45, 5.8, 2.4);
s.addText("Jäi tekemättä", {
  x: 7.1,
  y: 1.62,
  w: 5.2,
  h: 0.4,
  fontSize: 17,
  bold: true,
  color: C.accent6,
  isTextBox: true,
  margin: 0,
});
s.addText(
  [
    { text: "Sankaritilastot: pick- ja win-ratet", options: { bullet: true, breakLine: true } },
    { text: "Käyttöliittymätestit", options: { bullet: true, breakLine: true } },
    { text: "Testikattavuuden vienti SonarQubeen", options: { bullet: true, breakLine: true } },
    { text: "Aika meni datan laatuongelmiin", options: { bullet: true } },
  ],
  { x: 7.1, y: 2.08, w: 5.2, h: 1.6, fontSize: 13, color: C.text2, isTextBox: true, margin: 0, paraSpaceAfter: 5 }
);

const limits = [
  ["15 min", "Ilmoitukset tarkistetaan korkeintaan 15 minuutin välein, koska se on WorkManagerin lyhin jakso."],
  ["Ei aikataulua", "OpenDota ei kerro tulevia otteluita. Sovellus näkee vain sen, mikä on jo käynnissä."],
  ["Turnauskanava", "Watch-linkki vie turnauksen pääkanavalle, ei tiettyyn otteluun. Tätä ei väitetä muuksi."],
];
limits.forEach((l, i) => {
  const x = 0.7 + i * 4.07;
  card(s, x, 4.1, 3.76, 1.9);
  s.addText(l[0], {
    x: x + 0.25,
    y: 4.28,
    w: 3.26,
    h: 0.45,
    fontSize: 20,
    bold: true,
    color: C.accent1,
    isTextBox: true,
    margin: 0,
  });
  s.addText(l[1], {
    x: x + 0.25,
    y: 4.78,
    w: 3.26,
    h: 1.1,
    fontSize: 12,
    color: C.text2,
    isTextBox: true,
    margin: 0,
  });
});
body(s, "Rajoitukset on kirjattu myös README-tiedostoon ja raporttimuistiinpanoihin, jotta ne eivät unohdu.", {
  x: 0.7,
  y: 6.2,
  w: 11.9,
  h: 0.35,
  fontSize: 12,
  color: C.accent6,
});
s.addNotes(
  "Sovellus on valmis siinä mielessä, että kaikki suunnitellut ominaisuudet toimivat. Sankaritilastot jäivät, " +
    "koska aika meni datan laatuongelmien korjaamiseen. Se oli minusta oikea valinta: yksi lisänäkymä ei olisi " +
    "parantanut sovellusta yhtä paljon kuin se, että se nyt kertoo rehellisesti mitä tietää."
);

/* ---------------------------------------------------------- 15. kiitos */

s = pres.addSlide({ masterName: "SECTION", sectionTitle: "Opit" });
s.addText("KIITOS", { placeholder: "kicker" });
s.addText("Kysymyksiä?", { placeholder: "title" });
s.addText(
  "Dota 2 Esports Tracker  ·  Kotlin, Jetpack Compose, Material 3\n" +
    "Data: OpenDota  ·  4 647 koodiriviä  ·  94 testiä  ·  31 committia\n" +
    "Rakennettu Claude Code -työkalulla Android Studiossa 10.–16.12.2026",
  { placeholder: "body" }
);
s.addImage({ path: IMG + "roster-crop.png", x: 9.5, y: 1.9, w: 2.78, h: 3.73, objectName: "lopetuskuva" });
s.addNotes("Kiitos. Otan mielelläni kysymyksiä sekä sovelluksesta että työtavasta.");

/* ------------------------------------------------------------- kirjoita */

pres
  .writeFile({ fileName: OUT })
  .then(() => applyTheme(OUT, THEME))
  .then(() => console.log("kirjoitettu: " + OUT))
  .catch((e) => {
    console.error("VIRHE: " + e.message);
    process.exit(1);
  });
