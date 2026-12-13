# HA-Viewer

Preprosta Android aplikacija, ki prek REST API-ja Home Assistanta prebere stanja entitet iz pametne
hiše in jih prikaže po vrstah senzorjev. Aplikacija **samo bere**, ničesar ne vklaplja ali
izklaplja.

Projekt je nastal kot demonstracija tehnologije [Home Assistant](https://www.home-assistant.io/) pri
predmetu *Platformno odvisen razvoj aplikacij*.

## Pregled: od hiše do aplikacije

Home Assistant za hišo, ki jo je Anej postavil za Silvana, združuje [vpiši število] naprav in 1875
entitet.

![Home Assistant nadzorna plošča](docs/images/ha-dashboard.png)

Vsaka naprava je v HA entiteta s stanjem. Primer: senzor temperature v zavihku Tools, States.

![Entiteta v HA](docs/images/ha-states.png)

Isto stanje vrne REST API z enim klicem `GET /api/states/<entity_id>`:

![Odgovor API-ja](docs/images/api-response.png)

Aplikacija HA-Viewer tak odgovor prebere in ga prikaže na telefonu:

![Prikaz v aplikaciji](docs/images/temperature.png)

# 1. Primernost izbrane tehnologije

## Zakaj Home Assistant

Home Assistant je odprtokodna platforma za pametni dom, ki naprave različnih proizvajalcev združi na
enem mestu in jih izpostavi prek enotnega REST API-ja. To omogoča, da lastna aplikacija dostopa do
vseh naprav z enim protokolom. Tehnologije nismo obravnavali pri študiju.

## Prednosti

- Podpira zelo veliko integracij (senzorji, razsvetljava, energija, kamere).
- Deluje lokalno, brez obveznega oblaka, podatki ostanejo doma.
- Preprost REST API z avtentikacijo prek žetona.
- Aktivna skupnost in redne izdaje.

## Slabosti

- Zahteva lastno strojno opremo in vzdrževanje (posodobitve, varnostne kopije).
- API vrne zelo veliko podatkov (vse entitete naenkrat), kar mora odjemalec filtrirati.
- Dolgoživ žeton ima popoln dostop, zato ga je treba skrbno hraniti.
- Dostop od zunaj zahteva VPN ali drugo varno povezavo.

## Licenca

Apache License 2.0 (odprta koda).

## Število uporabnikov

Analitika je prostovoljna. Na [analytics.home-assistant.io](https://analytics.home-assistant.io/) je
trenutno 762,437 aktivnih namestitev, dejansko število je višje, ker analitiko vklopi manj kot
četrtina uporabnikov.

## Časovna in prostorska zahtevnost

- **Časovna:** en HTTP klic `GET /api/states` vrne vse entitete (linearno glede na njihovo število).
  V naši namestitvi je to [1875] entitet, odgovor pride takoj ob zahtevi.
- **Prostorska:** strežnik teče na Raspberry Pi ali strežniku, zgodovina se hrani v lokalni bazi
  (SQLite). Odjemalec drži v pomnilniku seznam entitet.

## Vzdrževanje

Repozitorij [home-assistant/core](https://github.com/home-assistant/core) je jedro platforme.
Aktivnih razvijalcev: [vpiši iz zavihka Contributors]. Zadnja izdaja: [vpiši iz zavihka Releases].
Izdaje izhajajo redno.

## Scenariji uporabe

1. Pregled temperatur v prostorih na telefonu.
2. Spremljanje proizvodnje in porabe električne energije (sončna elektrarna).
3. Opozorilo o skoraj prazni bateriji senzorjev.
4. Vklop ali izklop luči iz aplikacije.
5. Obvestilo, ko se odprejo vrata ali okno.
6. Zagon avtomatizacij (npr. ogrevanje) iz aplikacije.
7. Pregled stanja naprav, ko nismo doma (prek VPN).
8. Povezava lastne aplikacije z drugimi sistemi (npr. polnilnica električnega avtomobila).

# 2. Demo aplikacija

Aplikacija se poveže s Home Assistantom, prebere vse entitete in prikaže senzorje izbrane vrste
(temperatura, vlažnost, baterija, moč).

![Seznam temperatur](docs/images/temperature.png)

## Navodila za uporabo

1. V Home Assistantu ustvari dolgoživ žeton: *profil → Security → Long-lived access tokens → Create
   token*.
2. Kopiraj `local.properties.example` v `local.properties` in vpiši:
   ```properties
   HA_URL=http://192.168.x.x:8123
   HA_TOKEN=tvoj_zeton
   ```
3. Odpri projekt v Android Studiu, zaženi aplikacijo in pritisni **Connect**.
4. V spustnem seznamu izberi vrsto senzorja.

Aplikacija mora imeti omrežni dostop do Home Assistanta (isto omrežje ali VPN).

## Obravnava napak

- **Napačen žeton:** strežnik vrne `401`, aplikacija prikaže "Neveljaven žeton (401)".
- **Strežnik ni dosegljiv** (npr. VPN je izklopljen): aplikacija prikaže sporočilo o
  nedosegljivosti.

# 3. Uporaba v lastnem projektu

Aplikacija komunicira z napravo, kjer teče Home Assistant, prek lokalnega omrežja in VPN-ja.
Zasnovana je kot samostojen odjemalec. Isti pristop (REST klic z žetonom) bi lahko uporabili v
aplikaciji ChargeSpot, ki prikazuje polnilnice za električna vozila: domača polnilnica bi bila v
Home Assistantu entiteta, ChargeSpot bi njeno stanje prebral prek API-ja.

# Omejitve

- Promet je nešifriran (`http`), primerno samo za domače omrežje ali VPN.
- Žeton je ob gradnji vgrajen v aplikacijo (`BuildConfig`), zato je primerna le za demo na lastni
  napravi.
- Aplikacija samo bere stanja. Čas je prikazan v UTC.

# Viri

- [Home Assistant REST API](https://developers.home-assistant.io/docs/api/rest/)
- [Avtentikacija in žetoni](https://developers.home-assistant.io/docs/auth_api)
- [Licenca Apache 2.0](https://www.home-assistant.io/developers/license/)
- [Analitika](https://analytics.home-assistant.io/)

# Avtor

Anej Horvat, FERI, Univerza v Mariboru