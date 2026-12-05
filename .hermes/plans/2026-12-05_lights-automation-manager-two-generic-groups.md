# Lights Automation Manager — Two Generic Switch Groups Implementation Plan

> **For Hermes:** This is a change to the EXISTING, INSTALLED app `Lights Automation Manager` (installed App ID **784**). Do NOT create a new app. Per user convention, do NOT push to hub or git-commit unless ordered ("go" / "push"); "push" = hub deploy via `push_hubitat_local_file`, "push to git" = commit. **Status: PLAN ONLY — awaiting user review.**

> **Amendment 2026-12-05 (user approved with changes):** D3/D4 flipped — Evening advance and Day delay REMAIN for the generic lists. Implemented via `executeEveningModeLighting(Boolean fromAdvance=false)` (only the sunset-advance call applies generics as-if Evening; real Evening/applyCurrent calls skip it so the mode-event handler is the single applier, no duplicates) and Day applied inside `executeDayModeLighting()` (new handler defers Day), preserving `dayModeDelay`. Consequence: Done-in-Day does not reapply generics (same as old behavior). Other recommendations accepted as written (D1 On+Off lists per group, D2 Morning Holiday/PTO gate, D6 Away in neither by default). User ordered implement + push to hub; git commit NOT ordered.

**Goal:** Replace the single hardcoded `genericSwitches` list with **two separate device lists**, each with its **own mode list(s)**, so List 1 and List 2 can turn on/off in different modes.

**Architecture:** Keep the existing setting name `genericSwitches` for List 1 (existing device selections survive the update — no re-picking), add `genericSwitches2` for List 2, and give each list its own ON-mode and OFF-mode enum inputs — the exact proven pattern already used by the OFFICE LIGHTS group in this same file (`officeLightsOnModes` / `officeLightsOffModes`, `officeLightsModeHandler`). One new subscription handler `genericSwitchesModeHandler` (plus a small shared helper) applies both groups on every mode event and on save. Remove the 4 hardcoded generic blocks from the Night/Evening/Morning/Day handlers so there is a single control path.

**Tech Stack:** Hubitat Groovy app (single file: `Apps/LightsAutomationManager/LightsAutomationManager.groovy`, currently 1316 lines, definition v1.2.2). No new dependencies. Doc update in the sibling `LightsAutomationManager.md`.

---

## Current behavior (what exists today — verified in source)

- One input only, line 123: `input "genericSwitches", "capability.switch", title: "Generic Switches/Outlets (mode-controlled)", multiple: true`
- **No mode pickers at all.** Behavior is hardcoded in 4 blocks, each excluding the light strips (`lightStrip`/`lanStrip` by id):

  | Mode | Handler | Generic list today |
  |---|---|---|
  | Morning | `handleMorningMode()` lines 460–466 | **ON** — but only if NOT holiday and NOT PTO (lines 454–457); on holiday/PTO it is left untouched |
  | Evening | `executeEveningModeLighting()` lines 369–375 | **ON** (also fires early via the sunset Evening-advance, `checkAndExecuteEveningAdvance`) |
  | Night | `handleNightMode()` lines 296–302 | **OFF** |
  | Day | `executeDayModeLighting()` lines 524–530 | **OFF** (also delayed by `dayModeDelay` when configured, via `handleDayMode`) |
  | Away / anything else | `modeHandler` default case | **untouched** |

- Also applied on save: `updated()` → `applyCurrentModeLighting()` re-runs the Night/Evening/Morning handlers (Day deliberately does **not** reapply, lines 196–199).
- No other app in `Apps/` references `genericSwitches` (grep: only this file, 9 hits = 1 input + 4 blocks). Nothing cross-app to coordinate.
- Hub modes verified live 2026-12-05: `Morning, Day, Evening, Night, Away` (current: Day). Enum `options:` must use exactly these strings, with an explicit literal array (house rule — never rely on inferred enum values).

## Proposed behavior

- **List 1** = existing `genericSwitches` setting, title becomes "…List 1…". Selections carry over untouched.
- **List 2** = new `genericSwitches2` setting, empty until you pick devices.
- Each list gets **its own ON list and OFF list** (OfficeLights pattern):
  - mode ∈ ON list → group **ON**
  - else mode ∈ OFF list → group **OFF**
  - mode in neither list → **no action** (unchanged — this preserves today's Away behavior, and lets you e.g. leave a group alone in Away)
  - mode in both lists (your config error) → ON wins (if/else-if, same as OfficeLights); documented in the input descriptions.
- Strip exclusion preserved: `lightStrip`/`lanStrip` are filtered out of both lists, as today.
- Applied on every mode change **and** immediately on Done/save (via `initialize()`, like OfficeLights/SpecialLights).
- Suggested starting selections for List 1 (you pick these on the first save after the push — they reproduce today's hardcoded behavior): **ON = Morning, Evening · OFF = Night, Day**. Away in neither.

---

## Decisions needing your approval (recommendations marked ★ — if you just say "go", I use the ★ options)

- **D1 — Mode-list semantics ★:** On+Off lists per group (OfficeLights style, above) **vs** single ON list per group with forced OFF otherwise (SpecialLights style, only 2 enum inputs instead of 4). ★ On+Off: preserves Away-untouched and today's exact behavior; SpecialLights-style would force OFF in Away and every unlisted mode.
- **D2 — Morning Holiday/PTO gate ★ preserve:** Today Morning only turns generics ON when Holiday and PTO are both off. ★ Keep that gate inside the new handler (applies to both lists when Morning is an ON mode; gate = skip the ON, leave state as-is — exactly today's holiday/PTO Morning behavior for generics). Alternative: drop the gate (simpler; generics then come on Morning even on holiday/PTO — strips already behave that way in the else-branch).
- **D3 — Evening advance:** Today `executeEveningModeLighting()` also runs up to `eveningModeAdvance` minutes *before* the Evening mode (sunset advance), so generics currently come on early. ★ Accept that generics will now wait for the actual Evening mode event (OfficeLights/SpecialLights already work this way; strips/floods/night-light-off still advance — only generics change). Alternative: also call the generic handler as-if-Evening from `executeEveningModeLighting()` for full parity (extra duplicate on() on the real Evening event, slower due to verification waits).
- **D4 — Day delay:** Today the Day OFF waits `dayModeDelay` minutes if configured. ★ Accept immediate OFF on the Day mode event (same as Office/Special). Alternative: schedule the Day OFF with `runIn` — messier, races if mode changes again during the delay. Not recommended.
- **D5 — Apply-on-save in Day:** Today, clicking Done while in Day does **not** turn generics off (Day not reapplied). With the new handler called from `initialize()`, Done in Day **will** turn List 1 OFF (Day ∈ OFF list) — this is also how your picked modes take effect immediately without waiting for the next mode change. ★ Accept (matches Office/Special). Flagged because lights may toggle at the moment you save.
- **D6 — Away in options:** ★ Include `Away` in all four mode enums (so you *can* control generics in Away if you ever want), but put Away in **neither** list by default → Away remains "do nothing", as today.

**Rejected alternatives:**
- *Renaming `genericSwitches`* → would orphan existing device selections (settings are keyed by input name). Keep the name for List 1.
- *Leaving the 4 hardcoded blocks in place alongside the new handler* → two control paths fighting over the same devices (ordering-dependent). Remove them.
- *Two separate handlers (one per list)* → works, but duplicates logic; single handler + helper is the same behavior with one subscription. (Subscription order note: generic handler subscribed after `modeHandler`/Office/Special, so on overlap with those groups generics win on mode events — see Risks.)

---

## Task 1: Bump version + description in `definition()`

**Files:** Modify `Apps/LightsAutomationManager/LightsAutomationManager.groovy` line 21.

Change `v1.2.2` → `v1.3.0` and mention the two groups, e.g.:

```groovy
description: "Comprehensive lighting automation managing mode-based schedules, night mode lights, desk lighting, color strips, master controls, a mode-gated SpecialLights group, and two independently mode-controlled generic switch/outlet groups. Floods handle their own motion detection. v1.3.0",
```

**Verify:** No behavior change (full compile check is Task 6).

## Task 2: Replace the GENERIC section with two list sections

**Files:** Modify `Apps/LightsAutomationManager/LightsAutomationManager.groovy` lines 122–124 — replace the whole existing section with:

```groovy
        section("<b>═══════════════════════════════════════</b>\n<b>GENERIC SWITCHES & OUTLETS — LIST 1</b>\n<b>═══════════════════════════════════════</b>") {
            input "genericSwitches", "capability.switch", title: "Generic Switches/Outlets — List 1 (mode-controlled)",
                description: "List 1 devices (existing selections carry over from the old single list). Do not also put these devices in List 2, Night Mode Lights, Office Lights, or Special Lights.",
                multiple: true, required: false
            input "genericSwitchesOnModes", "enum", title: "Turn ON List 1 when entering:",
                description: "Modes that turn List 1 ON. To match the old hardcoded behavior: Morning, Evening.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
            input "genericSwitchesOffModes", "enum", title: "Turn OFF List 1 when entering:",
                description: "Modes that turn List 1 OFF. To match the old hardcoded behavior: Night, Day. A mode in neither list leaves List 1 unchanged (e.g. Away). If a mode is in both lists, ON wins.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
        }

        section("<b>═══════════════════════════════════════</b>\n<b>GENERIC SWITCHES & OUTLETS — LIST 2</b>\n<b>═══════════════════════════════════════</b>") {
            input "genericSwitches2", "capability.switch", title: "Generic Switches/Outlets — List 2 (mode-controlled)",
                description: "List 2 devices, controlled independently by their own mode lists below. Do not also put these devices in List 1 or any other light group.",
                multiple: true, required: false
            input "genericSwitches2OnModes", "enum", title: "Turn ON List 2 when entering:",
                description: "Modes that turn List 2 ON.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
            input "genericSwitches2OffModes", "enum", title: "Turn OFF List 2 when entering:",
                description: "Modes that turn List 2 OFF. A mode in neither list leaves List 2 unchanged. If a mode is in both lists, ON wins.",
                options: ["Morning", "Day", "Evening", "Night", "Away"], multiple: true, required: false
        }
```

Note: List 1's device input keeps the name `genericSwitches` (only the title changes) so the installed app's current selections survive. No `defaultValue` on the enums — same as every existing multi-enum in this file; you select the modes at first save (Task 5 step) and null/empty safely means "no action" until then.

**Verify:** Both sections render on the Settings page; List 1 still shows today's devices preselected.

## Task 3: Subscribe + initial apply in `initialize()`

**Files:** Modify `Apps/LightsAutomationManager/LightsAutomationManager.groovy`.

**Step 3a** — after the SpecialLights subscription (line 211):

```groovy
    subscribe(location, "mode", specialLightsModeHandler)
    subscribe(location, "mode", genericSwitchesModeHandler)
```

**Step 3b** — after the SpecialLights initial apply (line 255):

```groovy
    // Apply SpecialLights group based on current mode
    specialLightsModeHandler(null)

    // Apply generic switch lists based on current mode
    genericSwitchesModeHandler(null)
```

Because `updated()` already runs `unsubscribe()` → `initialize()`, the new subscription registers and both lists reconcile to the current mode the moment you click **Done** (see D5 for the Day consequence).

**Verify:** After save, logs show `Generic switches handler: current mode = <mode>` and a per-list ON/OFF/no-action line.

## Task 4: Add the handler + helper (after `specialLightsModeHandler`, i.e. after line 611, before the DESK LIGHTING HANDLERS banner)

Insert exactly (with D2 gate included — drop the Morning-gate block if you choose the D2 alternative):

```groovy
// ========================================
// GENERIC SWITCHES (LIST 1 & LIST 2) HANDLER
// ========================================

def genericSwitchesModeHandler(evt) {
    String currentMode = evt ? evt.value : location.mode
    logDebug "Generic switches handler: current mode = ${currentMode}"

    applyGenericSwitchGroup(genericSwitches, genericSwitchesOnModes, genericSwitchesOffModes, "GenericSwitches1", currentMode)
    applyGenericSwitchGroup(genericSwitches2, genericSwitches2OnModes, genericSwitches2OffModes, "GenericSwitches2", currentMode)
}

def applyGenericSwitchGroup(devices, onModes, offModes, String label, String currentMode) {
    if (!devices) {
        logDebug "No ${label} configured"
        return
    }

    def diagnostics = settings.enableDiagnostics != null ? settings.enableDiagnostics : false

    // Exclude light strips to avoid conflicts (same exclusion as the old hardcoded blocks)
    def switchesToControl = (devices instanceof List ? devices : [devices]).findAll { it.id != lightStrip?.id && it.id != lanStrip?.id }

    if (onModes?.contains(currentMode)) {
        // Preserve the old Morning behavior: generics do not turn on in Morning on Holiday/PTO
        if (currentMode == "Morning") {
            Boolean holidayOn = holiday && holiday.currentValue("switch") == "on"
            Boolean ptoOn = onPTO && onPTO.currentValue("switch") == "on"
            if (holidayOn || ptoOn) {
                logInfo "${label}: Morning ON skipped (Holiday: ${holidayOn}, PTO: ${ptoOn})"
                return
            }
        }
        if (diagnostics) logDeviceStates(switchesToControl, "${label}-${currentMode}")
        turnOnDevicesWithRetry(switchesToControl, label)
        logInfo "Turned ON ${switchesToControl.size()} ${label} device(s) for ${currentMode} mode"
    } else if (offModes?.contains(currentMode)) {
        if (diagnostics) logDeviceStates(switchesToControl, "${label}-${currentMode}")
        turnOffDevicesWithRetry(switchesToControl, label)
        logInfo "Turned OFF ${switchesToControl.size()} ${label} device(s) for ${currentMode} mode"
    } else {
        logDebug "${label}: no action for ${currentMode} mode (mode in neither ON nor OFF list)"
    }
}
```

Correctness notes: `evt ? evt.value : location.mode` mirrors `officeLightsModeHandler`/`specialLightsModeHandler` so it works as both a subscription and the `initialize()` null-call. `onModes?.contains(...)` null-guards the not-yet-configured case → no action (safe pre-configuration state). Reuses the existing retry/verify helpers and `logDeviceStates` — same mesh-safe behavior and log labels (`GenericSwitches1-<Mode>`, `GenericSwitches2-<Mode>`) as the blocks being removed.

**Verify:** `grep -n "def genericSwitchesModeHandler\|def applyGenericSwitchGroup"` shows exactly one definition each; no duplicate method names.

## Task 5: Remove the 4 hardcoded generic blocks

**Files:** Modify `Apps/LightsAutomationManager/LightsAutomationManager.groovy`. Delete each block (find by method, not just line number — lines shift after Tasks 2–4):

1. `handleNightMode()` — the `// Turn off generic switches…` block (currently lines 296–302).
2. `executeEveningModeLighting()` — the `// Turn on generic switches…` block (currently lines 369–375). *(Per D3★ the sunset advance no longer touches generics; strips/floods/night-light-off in this method are unchanged.)*
3. `handleMorningMode()` — the generic block inside `if (!holidayOn && !ptoOn)` (currently lines 460–466). Keep the surrounding if/else intact — it still governs the light strips. *(With the D2★ gate now in the handler, Holiday/PTO Mornings: generic ON skipped in the handler, strips still set — same end state as today.)*
4. `executeDayModeLighting()` — the `// Turn off all mode-controlled lights` block (currently lines 524–530). *(Per D4★ the Day OFF now fires on the mode event via the handler, not after `dayModeDelay`.)*

**Verify:** `grep -n "genericSwitches"` returns ONLY: the List 1 input + its 2 enums, the List 2 input + its 2 enums, and the 2 lines in `genericSwitchesModeHandler`. Zero references inside `handleNightMode` / `executeEveningModeLighting` / `handleMorningMode` / `executeDayModeLighting`. Also confirm `handleMorningMode` still compiles structurally (the `holidayOn`/`ptoOn` locals are still used by the strip branch).

## Task 6: Validate Groovy syntax on the hub

**Run:** `validate_groovy_syntax` (push-groovy MCP) with local file `Apps/LightsAutomationManager/LightsAutomationManager.groovy`.
**Expected:** No COMPILER FAIL errors. Fix any errors before proceeding. (If a local `groovy` parse is wanted first: stub Hubitat runtime classes as in the hubitat-groovy-apps skill — but the hub validator is authoritative.)

## Task 7 (docs): Update `LightsAutomationManager.md`

**Files:** Modify `Apps/LightsAutomationManager/LightsAutomationManager.md` — the "Generic Switches & Outlets" section (currently lines 61–64) and the example/troubleshooting mentions (lines 266, 275, 318). Rewrite to describe List 1 / List 2, their ON/OFF mode lists, neither-list = no action, ON-wins-on-overlap, don't-overlap-devices warning, Morning Holiday/PTO gate, and D3/D4/D5 behavior notes. (Leave `wiki-export/` alone — it's an export copy.)

## Task 8 (deploy — ONLY on explicit "go" / "push")

1. Resolve the code id for "Lights Automation Manager" via `search_hubitat_apps` at deploy time (do not trust a remembered number), then `push_hubitat_local_file` with **`target_app_id`** = that code id (arg name matters — `app_id` fails).
2. **You must open the app in Hubitat's UI and click Done.** Pushing updates source only; Done re-runs `updated()` → `initialize()`, registering the new subscription. ⚠️ Expect a possible immediate toggle on that Done depending on current mode (D5 — e.g. in Day, List 1 goes OFF if Day is in its OFF list once you've picked the modes).
3. **First-save configuration:** confirm List 1 devices are still selected; set List 1 ON = Morning, Evening / OFF = Night, Day (matches old behavior); pick List 2 devices + its ON/OFF modes; Done. (If you Done without picking modes first, handler safely no-ops.)
4. **Test matrix** (watch logs for `GenericSwitches1`/`GenericSwitches2`, and confirm only ONE generic ON/OFF per mode event — proves the old blocks are gone):
   - Morning → L1 ON (unless Holiday/PTO on, per D2); L2 per its lists.
   - Evening → per lists; also confirm sunset-advance still does strips/floods (generics wait for real Evening, per D3★).
   - Night → per lists (L1 OFF with suggested config).
   - Day → per lists, immediately (no `dayModeDelay` for generics, per D4★).
   - Away → no change unless Away was deliberately listed (D6★).
   - Regression: Night Mode Lights, Office Lights, SpecialLights, strips, floods, desk, master switch all behave as before.
5. Commit only on your separate say-so (convention: push ≠ commit).

**Rollback:** `git checkout -- Apps/LightsAutomationManager/LightsAutomationManager.groovy` (and .md), re-push + Done. List 1 selections survive rollback because the setting name `genericSwitches` never changed; orphaned List 2/mode settings are ignored by the old code.

---

## Risks / things to know

- **Same device in both lists (or in generic + Office/Special/Night groups):** dual control — last handler to run wins, ordering-dependent symptoms. The input descriptions warn against it; no code dedupe (YAGNI — your config, one place to look).
- **Save-time toggles (D5):** Done now reconciles generics in *every* mode including Day/Away(only if listed). Intended, but noticeable the first time.
- **Evening advance / Day delay no longer apply to generics (D3/D4★):** the two deliberate timing changes in this plan. Everything else about those paths is untouched.
- **Unconfigured modes = no action, not OFF:** until you pick List 1 modes at first save, List 1 simply stops responding to modes (devices keep their state). No accidental mass-off on upgrade.

## Acceptance Criteria

1. Settings show two sections — LIST 1 and LIST 2 — each with a device list and its own ON-mode and OFF-mode pickers (options exactly Morning, Day, Evening, Night, Away).
2. List 1's previously selected devices are still selected after push + Done (setting name preserved).
3. Mode ∈ a list's ON modes → that list ON; ∈ OFF modes → OFF; in neither → untouched; List 1 and List 2 act independently.
4. Exactly one generic ON/OFF log pair per list per mode event (old hardcoded blocks removed — no double control).
5. Strips excluded from both lists, as today; Morning Holiday/PTO gate preserved (D2★); Evening-advance/Day-delay changes as decided (D3/D4★).
6. Night Mode Lights, Office Lights, SpecialLights, strips, floods, desk, and master-switch behavior unchanged.
7. No COMPILER FAIL from hub syntax validation; docs updated; nothing pushed/committed without explicit go.
