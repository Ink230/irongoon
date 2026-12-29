<p align="center">
  <img src="image.png" alt="Irongoon">
</p>

<p align="center">
  Randomizer mod for <a href="https://github.com/Legend-of-Dragoon-Modding/Severed-Chains">Severed Chains</a>
</p>

# Soa sowed the seed
Randomize character and monster stats, change character and Dragoon elements, shuffle shop contents, and customize party availability. Choose a seed and tune individual options to shape your challenge, from a familiar adventure with QoL fixes to an Ironmon-inspired run.

Start with the included default configuration, then customize it through Irongoon's in-game settings. Irongoon and Severed Chains provide the configuration tools and game-data tables you need; no external config builder is required.

See the [Wiki Config Reference](https://github.com/Ink230/irongoon/wiki/Config-Reference) for individual settings, use the optional config builder at [dragoonmods.com](https://dragoonmods.com/), or configure a preset in-game.

## Story recruitment shuffle

In the native Irongoon configuration screen, open **PARTY** and select **Party Recruitment: RANDOM CAMPAIGN**. The campaign seed assigns all nine characters, including the starter, to the original story recruitment positions. Cutscene actors and dialogue remain unchanged.

```yaml
enableAllCharacters: STOCK
partyRecruitment: RANDOM_CAMPAIGN
partyRecruitmentReplacements: REPLACE
partyRecruitmentTemporaryRemovals: STORY_CONTROLLED
battleParty: STOCK
```

- `REPLACE` removes the outgoing assigned character at the Lavitz/Albert and Shana/Miranda handoffs; `RETAIN_AND_ADD` keeps them and unlocks the successor, allowing all nine characters in the available roster without increasing active battle-party size
- `STORY_CONTROLLED` follows temporary story absences for the assigned character; `IGNORED` keeps them available
- Either non-stock `enableAllCharacters` mode takes precedence: all nine characters are available from campaign start, recruitment cannot lock them, and neither temporary nor successor removals take them away
- Recruits inherit the story position's prepared level, XP, and equipment, including equipment normally restricted by gender or character. They keep their own identity and additions. Ordinary equipment-menu restrictions still apply after removing inherited gear
- These settings require a new campaign. The mapping and story progress are saved with each save; changing the recruitment settings or seed for an existing mapped save is rejected

Omitted recruitment settings default to stock behavior for existing profiles and saves. Battle Party and Dragoon-access settings remain separate.

For repeatable, headless checks against a matching SC distribution, build `assemble shadowJar`, then run `python tools/verify_party_recruitment.py --sc-distribution <SC distribution path>`. This runs actual SC script VM operations and binary save/load checks in an isolated directory under `build`; it does not replace visual gameplay QA.

## Addition colours and battle commands

In Character Elements, set `additionGuideColour` to `CHARACTER_ELEMENT` to follow the active characterâ€™s resolved element. Use `DRAGOON_ELEMENT` for their Dragoon element. Both the guide and `additionCounterColour` support `STOCK`, `RANDOM_CAMPAIGN` and `RANDOM_CHARACTER`. Counters also support `CONTRASTING` and `OPPOSING_ELEMENT`. Stock keeps your SC colours.

In Encounters, choose `battleCommands: RANDOM_CAMPAIGN` to repeat a set of restrictions whenever you meet the same formation, or `RANDOM_BATTLE` for a fresh roll each fight. The default is `STOCK`. Each checked command has an independent percentage chance of being disabled. Zero excludes a command. The menu keeps the same rolls when reopened. Story and tutorial restrictions take priority, and basic attacks stay available when an offensive alternative is missing.

Use `additionCounterShieldColour` for the independent shield colour and `battleCommandChangeCharacter` for the Change Character restriction. Custom swap policies require Future.

## Random encounters

These settings start off and apply only to verified random battles. Story fights, bosses and training keep their normal rules.

- Set `enemyFormation` to `RANDOM_CAMPAIGN` for a repeatable choice per area and original formation, or `RANDOM_BATTLE` to roll each fight. The default is `STOCK`
- `enemyFormationPool` defaults to `SAME_AREA`. Choose `GLOBAL` to include other areas. Replacements match the original music and escape chance. Rare formations are eligible, but most have no local match and stay unchanged
- Set `monsterBehaviour` to `SEEDED_FORMATION` to change the relative frequency of existing attacks by enemy and formation. Duplicates share preferences. `PASSIVE` skips ordinary actions for supported non-rare enemies. Unrecognized or modified scripts stay unchanged. The default is `MAINTAIN_STOCK`
- In non-rare battles, `battleDisableTurnRegen` stops positive turn recovery while preserving drains. `battleDisableHitRegen` stops MP and SP recovery from incoming hits. `battleDisableGuardHealing` removes base Guard healing while retaining damage reduction

# Builds & Releases

### [Latest Irongoon RB3](https://github.com/Ink230/irongoon/releases/tag/irongoon-rb3)

- Use 0.4.x from `main.rb3` with stock Severed Chains RB3 (release-3.0.0)
- Use 0.5.x from `main` with official SC main and 0.6.x from `main.future` with the matching spike bundle
- The previous experimental 0.5.1 belongs to the Future line. Back up saves and profiles before switching engines

### [Latest Irongoon Build](https://github.com/Ink230/irongoon/releases/tag/irongoon-latest)

- Built from Irongoon `main` against the latest [Severed Chains `main`](https://github.com/Legend-of-Dragoon-Modding/Severed-Chains)
- Download `irongoon-v<version>.zip` and extract it into SC's `mods` directory; SC is installed separately
- Remove the previous Irongoon JAR and back up your configuration before replacing the `irongoon` folder

### [Latest Irongoon Future](https://github.com/Ink230/irongoon/releases/tag/irongoon-future)

- Experimental builds from `main.future`, requiring SC `main.spike-testing`; expect breaking changes
- Download the `sc-modified-irongoon-<platform>.zip` bundle for your platform to get the matching SC build with Irongoon already installed
- Extract a platform bundle into a new directory and place your disc images in `isos`
- SC's upstream updater can replace the experimental engine changes and does not update Irongoon

### [Stable Releases](https://github.com/Ink230/irongoon/releases/latest)

- Use a stable release with the SC version specified in its release notes; the rolling Latest and Future builds are prereleases
- For local compatibility checks, build the target SC checkout first, then run `gradlew.bat compileJava assemble shadowJar test "-PscEngineJar=<SC checkout>/build/libs/lod-game-snapshot.jar"` from Irongoon. Tests use the matching SC libraries alongside that JAR

# Visuals

<img width="2554" height="1380" alt="image" src="https://github.com/user-attachments/assets/b2d4c1e5-568d-43c9-af06-aca6782f5841" />
<details>
  <summary>Expand more battle screens</summary>
  <img width="2554" height="1377" alt="image" src="https://github.com/user-attachments/assets/94797625-cc86-4ac2-8b59-5d82171d8668" />
  <img width="2555" height="1384" alt="image" src="https://github.com/user-attachments/assets/b58cded0-616f-4f11-95cf-a47ffd6973c6" />
</details>

<img width="1922" height="1373" alt="image" src="https://github.com/user-attachments/assets/5dcc7961-a835-42b7-bdbd-dabd08dba09a" />
<details>
  <summary>Expand more character stats</summary>

  <img width="1929" height="1362" alt="image" src="https://github.com/user-attachments/assets/76951e6b-b9b1-459b-84d3-a850f670aef5" />
  <img width="1923" height="1365" alt="image" src="https://github.com/user-attachments/assets/82c66e94-6f2a-4953-95aa-48ded169533c" />
</details>


<img width="1903" height="1373" alt="image" src="https://github.com/user-attachments/assets/02a24d45-22d7-4324-8271-dfe77d1f42e9" />
<details>
  <summary>Expand more menu settings</summary>
  
  <img width="1903" height="1369" alt="image" src="https://github.com/user-attachments/assets/fd2c5ba9-42ec-4f80-a364-05d0f2df22b6" />
  <img width="1903" height="1370" alt="image" src="https://github.com/user-attachments/assets/1ef4859b-d439-4e23-8b9b-8ebab41f3732" />
  <img width="1903" height="1372" alt="image" src="https://github.com/user-attachments/assets/fb0688e2-59c5-4b34-beb7-4a186deaae3c" />
</details>

# Irongoon Settings

Customize individual randomization options in-game or load a YAML profile. On current `main`, settings are selected in this order:

1. **Campaign settings**: an existing campaign's saved settings snapshot is authoritative, including when restored through a Severed Chains config preset
2. **YAML profiles**: when starting without a snapshot, Irongoon tries the remembered profile if enabled, then `default-ig.yaml`, then other valid `*-ig.yaml` profiles in filename order under `mods/irongoon/configs/`
3. **Legacy configuration**: if no profiles are available, Irongoon uses `mods/irongoon/config.yaml`, which is included in the mod download
4. **Built-in defaults**: if no usable configuration is available, Irongoon uses its built-in Blueprint settings

In the in-game editor, **Use settings** applies your choices to the campaign; saving a profile makes those settings reusable. Editing a YAML file does not automatically replace settings already saved into a campaign. Older campaigns without a snapshot migrate from `config.yaml` first when that file exists.

SC's preset list includes **Irongoon (Blueprint)**, which embeds the shipped defaults independently of local YAML profiles. Select it and use SC's **Add** action to create an editable copy. The built-in preset leaves the campaign seed unset so new campaigns use the current seed default.

**Active Configuration** shows the SC preset being edited and marks it **(Modified)** when SC settings or unapplied Irongoon edits differ. **Use settings** stages the draft without writing YAML. When editing an SC preset, return to SC's editor and accept its save prompt to persist the draft; declining discards it. **Load YAML Profile** stages a profile's values, while **Save YAML Profile**, **Save YAML As...**, and **Rename YAML Profile** explicitly manage files.

Preset integration uses SC #2811, now included in `main`. Registry-based selectors before campaign start still require the unmerged SC #2793, available in `main.spike-testing`; starting a campaign does not require that change.

For option names, modes, and examples, see the [Config Reference](https://github.com/Ink230/irongoon/wiki/Config-Reference) and [Config Template](https://github.com/Ink230/irongoon/wiki/Config-Template).

Addition and Dragoon-spell randomization are currently found in the Latest Irongoon Future build.

# Game data sources

Game data provides the starting values that your randomizer settings transform. Irongoon selects a source separately for each dataset:

- **Severed Chains** supplies monster stats directly
- **Bundled CSV tables** supply character and dragoon progression, addition hits, and addition unlock levels where SC does not expose a complete table
- **CSV overrides** let you supply fixed data by enabling `csvDataOverrides: TRUE` in your active configuration and placing matching files in `mods/irongoon/irongoon-data/`

With overrides disabled, character, dragoon, and monster tables also receive live updates from SC events after higher-priority mods have modified them. With overrides enabled, a matching CSV becomes a fixed source for that dataset; missing files follow the normal source selection. An invalid override reports an error instead of silently falling back.

Recognized filenames are `scdk-character-stats.csv`, `scdk-dragoon-stats.csv`, `scdk-monster-stats.csv`, `scdk-addition-stats.csv`, and `scdk-addition-unlock-levels.csv`. The default download includes these tables, so editing game data is optional.

We try to develop Irongoon to be as mod-friendly and as mod-compatible as possible.

# Irongoon Rules
The [Irongoon Rules](https://gist.github.com/Ink230/76197fd8251de5e0927d99077e0c1124) is a WIP goal of capturing the Ironmon essence.

Some rules are currently impossible, not implemented, or need further discussion on their worth.

# Contributing

Anyone is welcome to contribute via Pull Requests or ideas on [Discord](https://discord.gg/legendofdragoon).

# Credits / Resources

### [Monoxide](https://github.com/LordMonoxide)

- Creating Severed Chains

### [Zychronix](https://github.com/Zychronix)

- Compiling and maintaining the various LoD stats in use by the community

### [Ironmon 101](https://gist.github.com/valiant-code/adb18d248fa0fae7da6b639e2ee8f9c1)

### [Community LoD Discord](https://discord.gg/rQWXgK5)
