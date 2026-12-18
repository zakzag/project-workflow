# Spec-driven fejlesztőeszköz — MVP koncepció (munkacím)

> Státusz: vázlat, a scope folyamatosan bővül. Rögzített döntések: lásd a 17. szakaszt.

## 1. Cél

Olyan eszköz, ami a szoftverfejlesztés elejét gyorsítja és minőségibbé teszi:
**beszélgetve kinyerni a követelményeket**, azokból **géppel olvasható modellt** és
**kiváló Jira ticketeket** gyártani, valamint **meglévő ticketeket minőségkapukon
átvizsgálni** addig, amíg minden zöld nem lesz. Később (2. kör) a zöld specből kódot
is generál.

## 2. MVP hatókör

Két belépési mód:

- **A) Greenfield:** interjú → követelménymodell → szoftverleírás + epic/storyk → **Jira vagy Markdown mappa**.
- **B) Csatlakozás meglévő projekthez:**
  1. ticketek kiválasztása (Jira-ból **vagy** Markdown mappából, többszörös kijelölés)
  2. quality gate-ek kiválasztása
  3. audit: ticket × gate → megállapítások
  4. javítás-loop, amíg minden zöld
  5. opcionális `doc-conformance` ellenőrzés

Nem része az MVP-nek: kódgenerálás, tesztelés (2. kör).

## 3. Integrációk (áttekintés)

Külső rendszerek, amikhez a szoftver kapcsolódik; a részletek a hivatkozott szakaszokban.

| Integráció | Típus | Szerep | Státusz |
|---|---|---|---|
| Jira / Atlassian | ticketing | olvasás + kitolás | MVP |
| Markdown mappa | ticketing | local, git-verziózott | MVP |
| OpenAI | LLM provider | generálás / ellenőrzés | MVP |
| Claude (Anthropic) | LLM provider | generálás / ellenőrzés | MVP |
| OpenAI-compatible (DeepSeek, OpenRouter, DeepInfra, LM Studio, Unsloth, vLLM/Ollama) | LLM provider | generálás / ellenőrzés | MVP |
| Confluence | dokumentáció | `doc-conformance` forrás (opció) | MVP (opció) |
| GitHub | SCM | repo/branch, később PR | később |
| Bitbucket | SCM | repo/branch | később |
| VS Code | IDE | panel (wrapper) | MVP |
| WebStorm / JetBrains | IDE | panel (wrapper) | MVP |
| Docker | deployment | self-hosted image | MVP |

Referencia (nem függőség): **GitHub Spec Kit** — módszertan + sablonok.

## 4. Egyetlen igazságforrás (a projekt saját kódjára)

A projekt (a kódbázis) definíciói **egy helyen** élnek, a többi csomag **fogyasztja**,
nem másolja. Egy módosítás egy helyen történik, mindenki onnan kapja.

- **Sémák és típusok egyszer** — a követelménymodell, gate, modell, prompt, beállítás
  JSON-sémái és TS-típusai a `core`-ban (vagy egy `contracts` csomagban) vannak;
  a `web`, `server` és az IDE-wrapperek onnan importálnak (típus + validátor).
- **Konfigséma egyszer** — a beállítások formai leírása a `core`-ban; az admin UI és
  a WebStorm/VS Code panelek ebből generálják az űrlapokat, nem deklarálnak külön.
- **Konstansok, enumok, hibakódok** egyszer, importálva.
- **Nincs copy-paste** a csomagok között; a duplikáció anti-minta.
- A Turborepo a `core` buildjéből publikálja a típusokat/sémákat, a fogyasztók azt használják.

(Az eszköz által *gyártott* kimenetek származtatási szabálya külön téma — lásd 7. szakasz.)

## 5. Futási felületek

- **IDE panel:** VS Code (webview) + WebStorm/JetBrains (JCEF), saját **beállítások panellel**.
- **Önálló web UI:** local szerveren fut, **admin oldallal**.
- **Docker image:** self-hosted telepítés.

Mindhárom ugyanazt a React/Vite felületet és a headless `core`-t használja; a
beállításokat a `core` tartja, a felületek csak megjelenítik/szerkesztik ugyanazt a
konfigsémát.

## 6. Fázisok (Spec Kit alapján, saját alakban)

```
constitution → specify/interjú → gate (G1) → render
                                     ↓
                    (2. kör) plan → tasks → implement → converge (G2)
```

- **constitution** — projekt szintű, nem-alkuképes szabályok.
- **specify/interjú** — követelmények + pontosító kérdések.
- **gate (G1)** — ticket/spec minőségkapu.
- **render** — `spec.md`, JSON séma, Gherkin, Jira epic/storyk vagy Markdown ticketek.
- **(2. kör)** implement + converge, G2 kapuval (teszt / build / typecheck).

## 7. Gépi séma (vázlat)

```yaml
project:
  name, description, constitution
actors:
  - id, name, role
features:
  - id, title, rationale, actors, stories
stories:
  - id, actor, goal, description
    acceptance: [Given/When/Then]
    edgeCases, nonGoals, technicalHints
    dependencies, estimate, status
nfr:
  - category, requirement
```

JSON Schema-val validálva; ez az egyetlen igazságforrás, amiből minden kimenet
származtatható.

## 8. Quality gate alrendszer

Szabálytípusok:

1. **Deklaratív** — kód nélkül („legyen actor", „min. 2 Given/When/Then", regex).
2. **Prompt-alapú** — LLM + elvárt verdict-séma.
3. **Kódszabály** — TS függvény, ami ticket + kontextus → megállapítások.

Minden szabályhoz: `id`, `name`, `description`, `scope` (epic/story/task),
`súlyosság` (error/warning/clarification), `javasolt akció`
(bővíteni/átírni/törölni/hozzáadni/kérdezni), `enabled`.

Külön **admin felület**:

- lista (beépített + custom, szűrhető, ki/bekapcsolható)
- CRUD (deklaratív űrlap / prompt / kód)
- tesztelés minta-ticketen
- szabálykészletek (profile-ok, pl. „MVP minimum", „szigorú")
- export/import (JSON, verziózható)

## 9. Modell-regiszter (provider réteg)

Külön **Modellek** oldal (admin) + IDE beállítások panel, ahol névvel ellátott
modelleket lehet felvenni és rendelkezésre bocsátani.

Egy bejegyzés: `név`, `provider típus`, `baseURL`, `model id`, `apiKey referencia`,
`képességek` (strukturált output, tool calling, vision).

Provider típusok és a vezetékes adapter:

| Típus | Adapter |
|---|---|
| OpenAI | OpenAI-kompatibilis |
| OpenAI-compatible (DeepSeek, OpenRouter, DeepInfra, LM Studio, Unsloth, vLLM/Ollama) | OpenAI-kompatibilis |
| local | OpenAI-kompatibilis (LM Studio/Ollama szerver) |
| Claude (Anthropic) | Anthropic Messages API (külön adapter) |

Tehát két vezetékes adapter elég: **OpenAI-kompatibilis** + **Anthropic**.

A modellek **szerepekhez** rendelhetők, így minden feladatra más modell használható:

- `interview` (interjú)
- `gate-check` (szabályellenőrzés)
- `generate` (spec/ticket generálás)
- `doc-conformance` (dokumentáció-megfelelőség)
- `codegen` (2. kör)

Minden szerephez van default modell; projektenként felülírható.

Az API kulcsok **nem** a modellbejegyzésben, hanem a secret-tárban élnek (lásd 16.),
a bejegyzés csak hivatkozik rájuk.

Strukturált output + fallback JSON-kinyerés + determinisztikus validátor.

## 10. Promptek / rendszerpromptok

Külön **Promptok** oldal az adminban, ahol személyeket/szerepeket lehet felvenni,
mint pl. „te egy szerkesztő vagy, aki…".

- Egy prompt: `név`, `leírás`, `szöveg` (rendszerprompt / persona), `cél-szerep`
  (interview / gate-check / generate / doc-conformance / codegen), opcionális
  template-helyek (`{{project}}`, `{{ticket}}`, `{{constitution}}`).
- **Szerep = modell + prompt + kimeneti séma.** A 9. szakasz szerepeihez így
  prompt is rendelhető, nem csak modell.
- Globális default promptok + projektenkénti felülírás (lásd 11.2).
- Verziózható, export/import; a Spec Kit `constitution/spec/plan` sablonjainak
  a prompt-oldali párja.

## 11. Beállítások (két szint)

Két külön szint, két külön felület:

### 11.1 Szoftverszintű (globális)

- Modellek (modell-regiszter + API kulcs hivatkozások)
- Beépített / custom gate-ek katalógusa
- Alapértelmezett szabálykészletek (gate profile-ok)
- Alapértelmezett modell- és prompt-szerep hozzárendelés
- Általános: UI, hálózat/proxy, secret-tár beállítás

### 11.2 Projektszintű (külön oldal projektenként)

- **Ticket backend:** `jira` | `markdown`
  - ha jira: `project key` + `site` (pl. `xxx.atlassian.net`)
  - ha markdown: ticketek mappa (pl. `.spec/tickets/`)
- **Quality gate-ek:** mely szabályok futnak (vagy egy kiválasztott gate profile)
- **Constitution:** projekt szintű nem-alkuképes szabályok (Spec Kit mintájára)
- **Tech stack / korlátok:** nyelv(ek), keretrendszer, korlátozások
- **Modell- és prompt-szerep felülírás:** melyik modell + prompt fut az interjúra / gate-re / generálásra
- **Renderelési célok:** `spec.md` / `plan.md` / `tasks.md` / Gherkin / JSON / Jira / Markdown
- **doc-conformance forrás:** választható a 3 közül (generált spec / repo-dokumentum / Confluence), projektenként eltárolva
- **Repo-integráció:** monorepo almappa, (később) GitHub/Bitbucket repo + branch
- **Futás/folytathatóság:** checkpoint helye, LLM-cache

Egy konfigséma, több felület: admin oldal + WebStorm/VS Code beállítások panel;
a tárolást és érvényesítést a `core` végzi. A projektbeállítás a repoban
`.spec/project.json`-ban, a globális a user szintű konfigban él (lásd 16.).

## 12. Idempotencia és folytathatóság

Kemény követelmény: ha egy folyamat megáll, **egy gombnyomással** lehessen folytatni,
semmi ne készüljön el kétszer.

Megoldás:

- **Checkpointolt lépésmotor** — minden folyamat lépésekből áll; minden lépésnek van
  `id`, `inputHash`, `status` (pending/running/done/failed), `result`.
- Minden lépés után **perzisztálás**; folytatáskor a `done` lépések kimaradnak, csak a
  `failed`/`pending` lépés fut újra.
- **Idempotens külső hatások** — Jira műveleteknél idempotencia-kulcs, illetve a
  létrehozott issue kulcs/link a state-ben tárolódik, így újraindulás nem duplikál.
- **LLM-hívás cache** — `inputHash` szerint; ugyanaz a kérés nem hív újra (költség + determinisztikus viselkedés).
- **„Folytatás" gomb** a UI-n — a hibás lépéstől indul újra.

Cél: *at-least-once* végrehajtás + idempotens hatások = gyakorlatilag *exactly-once*.

## 13. Események, logolás és telemetria

Rengeteg, adatgazdag esemény keletkezhet → strukturált, testreszabható event-log,
külön **Logok** oldallal.

- **Strukturált események** (JSON): `ts`, `level`, `runId`, `stepId`, `task/role`,
  `model`, `tokenUsage` (in/out), `durationMs`, `project`, `source`, `error`,
  `correlationId`, szabadon bővíthető mezők.
- **Egyesített stream** — az operatív naplók (debug/info/warn/error) és a domain
  események (LLM-hívás, step-kész, gate-eredmény, Jira művelet) együtt.
- **Customizálható** — log-szint, komponensenkénti szűrés, extra mezők, mintavételezés
  nagy volumenre, megőrzési idő (retention).
- **Secret-maszkolás** — API kulcs, token, prompt-tartalom alapból redaktálva.
- **Logok oldal** (MVP): élő/tail nézet, szűrés (idő/szint/run/projekt/feladat/modell),
  esemény-részletek, keresés.
- **Statisztika** (nem MVP, később): token/költség feladatonként, modellenként,
  projektenként, futási idő, hibaráta.

## 14. Ticket backendek (Jira + Markdown)

A ticketing nem Jira-függő: egy közös `issue-provider` interfész mögött két backend:

- **Jira** — projekt/ticket listázás és kiválasztás, olvasás, epic/storyk létrehozása
  (idempotensen), a már működő Atlassian MCP/REST integrációra építve.
- **Markdown mappa** — ticketek egy dedikált folderben (pl. `.spec/tickets/`),
  ticketenként egy `.md` fájl; a tartalom **YAML frontmatter** + kötött szekciók,
  így a gépi sémával oda-vissza konvertálható.

A gate-ek, az audit-loop és a doc-conformance **backend-függetlenül** működnek:
ugyanaz a követelménymodell, csak más a forrás/cél.

Markdown ticket vázlat:

```markdown
---
id: STORY-001
type: story
actor: Felhasználó
status: draft
dependencies: []
---

# Cím

## Cél
…

## Leírás
…

## Elfogadási feltételek
- Given … When … Then …

## Élesetek
…

## Non-goals
…

## Technikai hintek
…
```

A Markdown backend haszna: git-verziózható, Jira nélkül is használható (offline /
Docker), és a fájlnevek az `id`-ből származnak, így a kiírás idempotens.

## 15. Docker

- multi-stage Node build → slim runtime image
- konfiguráció env-változókból (provider, Jira, port)
- volume a perzisztens adatoknak (szabályok, projektek, beállítások, run-state)
- `docker-compose.yml` a gyors indításhoz

## 16. Tárolás

| Mit | Hol |
|---|---|
| Nem titkos beállítás | fájlban (JSON/YAML), git-verziózva |
| Secret (API kulcs, Jira token) | OS keychain / env var / külön `credentials` fájl (gitignore, 0600) |
| Projekt adat (constitution, gate-választás, szabályok, spec-ek, auditok) | `.spec/` a repoban, git-verziózva |
| Run-state / checkpointok | SQLite (vagy JSONL), a folytathatósághoz |
| Események / logok | SQLite vagy append-only JSONL, retention + rotáció |

A beállítások a fájlrendszerben élnek; adatbázist (beágyazott SQLite) a
folytatható futás-state-hez, az esemény-naplóhoz és a későbbi statisztikához
használunk.

## 17. Rögzített döntések

- **Projekt név:** a workspace könyvtár neve → `2026-12-17-Project-workflow`.
  (npm package névben kisbetűs slug használható, pl. `2026-12-17-project-workflow`.)
- **doc-conformance forrás:** a 3 közül választható (generált spec / repo-dokumentum /
  Confluence), módosítható, a projektbeállításokban (`.spec/project.json`) tárolva.
- **Stack:** pnpm monorepo + TypeScript + `core` + React/Vite web UI. Az IDE-wrapperek
  (VS Code, JetBrains/WebStorm) **külön, moduláris helyen**, a fő kódtól elválasztva.

## 18. Monorepo felépítés

```text
2026-12-17-Project-workflow/          ← projekt gyökér (= workspace név)
  packages/
    core/                             ← headless TS mag (modell, provider, interjú, gate, renderer, jira, log, tárolás)
    web/                              ← React/Vite UI (közös panel; standalone + webview)
    server/                           ← Node szerver (core + web kiszolgálás; Docker entry)
  ide/                                ← IDE-wrapperek, a fő kódtól elválasztva
    vscode/                           ← VS Code extension (csak beágyazás)
    jetbrains/                        ← WebStorm/JetBrains plugin (csak beágyazás)
  docs/
    concepts/                         ← koncepciós dokumentumok
```

A wrapperek csak a `web` panelt ágyazzák be, üzleti logikát nem tartalmaznak;
minden logika a `core`-ban van.

## 19. Repo / GitHub konfiguráció

A repoban egyszer rögzített, GitHubhoz (és más agentekhez) szóló fájlok:

- `.github/copilot-instructions.md` — a fő Copilot instrukció (SSOT).
- `AGENTS.md` — cross-agent (Codex / Cursor / Claude), vékony pointer a Copilot fájlra (ne duplázzuk).
- `.github/instructions/*.md` — opcionális, feature/package szintű szabályok.
- `.github/workflows/ci.yml` — `pnpm install` + turbo build / lint / typecheck / test; később Docker publish + release.
- `.github/PULL_REQUEST_TEMPLATE.md`, `.github/ISSUE_TEMPLATE/*.md` — saját ticket-minőségi szabályainkkal (dogfooding).
- `CONTRIBUTING.md`, `CODEOWNERS`, `SECURITY.md`, `.gitattributes`, `dependabot.yml`.

MCP a repoban (agenteknek) — repo-szintű MCP konfig, ami regisztrálja:

- **Atlassian MCP** (Jira) — a token env/credential-ből, soha nem commitolva.
- **saját MCP szerver** (`my-tools` → web / memory / fs / cmd / ssh) — útvonal env-ből vagy relatívan.
- (később) **spec-tool saját MCP**-je, amikor a `core` kiteszi magát MCP-ként.
- (opció) **GitHub MCP server** a repo/PR automatizáláshoz.

Elv: a secret-ek nem kerülnek a repoba; a konfig egyszer van, és az IDE + agentek ugyanazt használják.
