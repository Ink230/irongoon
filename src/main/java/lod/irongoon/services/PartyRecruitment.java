package lod.irongoon.services;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import legend.core.tags.IntTag;
import legend.core.tags.ListTag;
import legend.core.tags.MapTag;
import legend.core.tags.RegistryIdTag;
import legend.core.tags.StringTag;
import legend.game.characters.CharacterData2c;
import legend.game.types.GameState52c;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.data.EnableAllCharacters;
import lod.irongoon.data.PartyRecruitmentReplacements;
import lod.irongoon.data.PartyRecruitmentTemporaryRemovals;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static legend.game.characters.CharacterData2c.CAN_BE_IN_PARTY;
import static legend.game.characters.CharacterData2c.IN_PARTY;
import static legend.game.characters.CharacterData2c.TEMPORARILY_REMOVED_FROM_PARTY;

/** Owns the original story roles and projects them only while a field script's VM executes. */
public final class PartyRecruitment {
    private static final PartyRecruitment INSTANCE = new PartyRecruitment();
    private static final int CHARACTER_COUNT = 9;
    private static final int FORMAT_VERSION = 1;
    private static final int AVAILABLE = IN_PARTY | CAN_BE_IN_PARTY;

    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private final RecruitmentCharacters characters = RecruitmentCharacters.getInstance();
    private final List<CharacterData2c> gameplayCharacters = new ArrayList<>();
    private final List<CharacterData2c> storyCharacters = new ArrayList<>();
    private final Map<Integer, Boolean> changedCharacters = new LinkedHashMap<>();
    private final IntList previousParty = new IntArrayList();

    private GameState52c game;
    private int[] assignments;
    private int recruited;
    private int initialized;
    private int retired;
    private int scriptIndex = -1;
    private String campaignPolicy;

    private PartyRecruitment() {}

    public static PartyRecruitment getInstance() {
        return INSTANCE;
    }

    public boolean configured() {
        return this.config.partyRecruitment != lod.irongoon.data.PartyRecruitment.STOCK
            || this.config.partyRecruitmentReplacements != PartyRecruitmentReplacements.REPLACE
            || this.config.partyRecruitmentTemporaryRemovals != PartyRecruitmentTemporaryRemovals.STORY_CONTROLLED;
    }

    public boolean isProjecting() {
        return this.scriptIndex != -1;
    }

    public GameState52c gameState() {
        return this.game;
    }

    public int projectedScriptIndex() {
        return this.scriptIndex;
    }

    public void newCampaign(final GameState52c game, final int[] assignments) {
        this.reset(game);
        if(!this.configured()) return;
        this.validateAssignments(assignments, game.charData_32c.size());
        this.assignments = assignments.clone();
        this.campaignPolicy = this.policy();
        this.gameplayCharacters.addAll(game.charData_32c);
        for(final CharacterData2c character : this.gameplayCharacters) {
            this.storyCharacters.add(this.characters.copyStoryCharacter(game, character));
        }

        final IntList startingParty = new IntArrayList(game.charIds_88);
        for(int role = 0; role < CHARACTER_COUNT; role++) {
            if((this.storyCharacters.get(role).partyFlags_04 & IN_PARTY) != 0) this.recruited |= 1 << role;
            if(this.unlockAll() || (this.recruited & 1 << role) != 0) this.initializeCharacter(role);
        }
        this.publishAvailability();
        this.publishParty(startingParty);
    }

    public void gameLoaded(final GameState52c game) {
        // NewGameEvent is followed by GameLoadedEvent for the same state, before its initial save.
        if(this.game != game) this.reset(game);
    }

    private void reset(final GameState52c game) {
        if(this.isProjecting()) throw new IllegalStateException("Cannot replace recruitment state during a script projection");
        this.game = game;
        this.assignments = null;
        this.campaignPolicy = null;
        this.recruited = 0;
        this.initialized = 0;
        this.retired = 0;
        this.gameplayCharacters.clear();
        this.storyCharacters.clear();
        this.changedCharacters.clear();
        this.previousParty.clear();
    }

    public void beginScript(final GameState52c game, final int scriptIndex) {
        if(!this.configured() && this.assignments == null) return;
        this.requireState(game);
        if(this.isProjecting()) throw new IllegalStateException("Nested recruitment script projection");

        this.previousParty.clear();
        this.previousParty.addAll(game.charIds_88);
        final IntList storyParty = new IntArrayList();
        for(final int character : game.charIds_88) storyParty.add(this.roleFor(character));

        for(int role = 0; role < CHARACTER_COUNT; role++) {
            if((this.recruited & 1 << role) != 0 && (this.retired & 1 << role) == 0) {
                this.characters.copyProgress(this.gameplayCharacters.get(this.assignments[role]), this.storyCharacters.get(role), true);
            }
        }
        game.charData_32c.clear();
        game.charData_32c.addAll(this.storyCharacters);
        game.charIds_88.clear();
        game.charIds_88.addAll(storyParty);
        this.scriptIndex = scriptIndex;
    }

    public void endScript() {
        if(!this.isProjecting()) return;
        final IntList storyParty = new IntArrayList(this.game.charIds_88);
        // Restore native identities before callbacks, equipment effects, menus, battle loading, or saves.
        this.game.charData_32c.clear();
        this.game.charData_32c.addAll(this.gameplayCharacters);
        this.game.charIds_88.clear();
        this.game.charIds_88.addAll(this.previousParty);
        this.scriptIndex = -1;

        for(int role = 0; role < CHARACTER_COUNT; role++) {
            final int bit = 1 << role;
            final boolean firstJoin = (this.recruited & bit) == 0 && (this.storyCharacters.get(role).partyFlags_04 & IN_PARTY) != 0;
            if(firstJoin) this.recruited |= bit;
            if((this.recruited & bit) == 0 || (this.retired & bit) != 0) continue;
            if((this.initialized & bit) == 0) {
                this.initializeCharacter(role);
            } else if(!firstJoin) {
                final CharacterData2c character = this.gameplayCharacters.get(this.assignments[role]);
                final CharacterData2c story = this.storyCharacters.get(role);
                if(character.level_12 != story.level_12 || character.dlevel_13 != story.dlevel_13) {
                    this.changedCharacters.putIfAbsent(this.assignments[role], false);
                }
                this.characters.copyProgress(story, character, true);
            }
        }
        this.publishAvailability();
        this.publishParty(storyParty);
    }

    public void clonedCharacter(final CharacterData2c source, final CharacterData2c destination) {
        if(!this.isProjecting()) return;
        final int from = this.storyCharacters.indexOf(source);
        final int to = this.storyCharacters.indexOf(destination);
        if(from == 1 && to == 5 || from == 2 && to == 8) this.retired |= 1 << from;
    }

    private void initializeCharacter(final int role) {
        final int character = this.assignments[role];
        this.characters.copyProgress(this.storyCharacters.get(role), this.gameplayCharacters.get(character), false);
        this.initialized |= 1 << role;
        this.changedCharacters.put(character, true);
    }

    public Map<Integer, Boolean> takeChangedCharacters() {
        final Map<Integer, Boolean> changes = new LinkedHashMap<>(this.changedCharacters);
        this.changedCharacters.clear();
        return changes;
    }

    private boolean unlockAll() {
        return this.config.enableAllCharacters != EnableAllCharacters.STOCK;
    }

    private boolean temporarilyRemoved(final int flags) {
        return (flags & TEMPORARILY_REMOVED_FROM_PARTY) != 0 || (flags & AVAILABLE << 8) != 0 && (flags & AVAILABLE) == 0;
    }

    private void publishAvailability() {
        for(int role = 0; role < CHARACTER_COUNT; role++) {
            final int bit = 1 << role;
            int flags = this.storyCharacters.get(role).partyFlags_04;
            if(this.unlockAll()) {
                flags = flags & ~TEMPORARILY_REMOVED_FROM_PARTY | AVAILABLE;
            } else if((this.retired & bit) != 0) {
                flags &= ~(AVAILABLE | TEMPORARILY_REMOVED_FROM_PARTY);
                if(this.config.partyRecruitmentReplacements == PartyRecruitmentReplacements.RETAIN_AND_ADD && (this.recruited & bit) != 0) {
                    flags |= AVAILABLE;
                }
            } else if(this.config.partyRecruitmentTemporaryRemovals == PartyRecruitmentTemporaryRemovals.IGNORED
                && (this.recruited & bit) != 0 && this.temporarilyRemoved(flags)) {
                flags = flags & ~TEMPORARILY_REMOVED_FROM_PARTY | AVAILABLE;
            }
            this.gameplayCharacters.get(this.assignments[role]).partyFlags_04 = flags;
        }
    }

    private void publishParty(final IntList storyParty) {
        this.game.charIds_88.clear();
        for(final int role : storyParty) {
            if(role < 0 || role >= CHARACTER_COUNT) throw new IllegalStateException("Invalid story party character " + role);
            final int character = this.assignments[role];
            if(this.available(character)) this.game.charIds_88.add(character);
        }
        for(final int character : this.previousParty) {
            final int role = this.roleFor(character);
            if(this.game.charIds_88.size() >= 3) break;
            if(this.available(character) && !this.game.charIds_88.contains(character)
                && this.temporarilyRemoved(this.storyCharacters.get(role).partyFlags_04)) {
                this.game.charIds_88.add(character);
            }
        }
        if(this.game.charIds_88.isEmpty()) {
            for(final int character : this.assignments) {
                if(this.available(character)) {
                    this.game.charIds_88.add(character);
                    break;
                }
            }
        }
    }

    private boolean available(final int character) {
        return (this.gameplayCharacters.get(character).partyFlags_04 & IN_PARTY) != 0;
    }

    private int roleFor(final int character) {
        for(int role = 0; role < this.assignments.length; role++) {
            if(this.assignments[role] == character) return role;
        }
        throw new IllegalStateException("Character " + character + " is absent from the recruitment mapping");
    }

    private String policy() {
        return this.config.seed + ":" + this.config.partyRecruitment + ":" + this.config.enableAllCharacters
            + ":" + this.config.partyRecruitmentReplacements + ":" + this.config.partyRecruitmentTemporaryRemovals;
    }

    private void requireState(final GameState52c game) {
        if(this.game != game || this.assignments == null) {
            throw new IllegalStateException("Recruitment state is missing; story recruitment settings require a new campaign");
        }
        if(!this.policy().equals(this.campaignPolicy)) {
            throw new IllegalStateException("Recruitment settings or seed differ from this save; restore the campaign settings or start a new campaign");
        }
    }

    private void validateAssignments(final int[] assignments, final int characterCount) {
        if(characterCount != CHARACTER_COUNT || assignments.length != CHARACTER_COUNT) {
            throw new IllegalStateException("Story recruitment requires the nine original character positions");
        }
        int seen = 0;
        for(final int character : assignments) {
            if(character < 0 || character >= CHARACTER_COUNT || (seen & 1 << character) != 0) {
                throw new IllegalStateException("Invalid or duplicate recruitment assignment " + character);
            }
            seen |= 1 << character;
        }
    }

    public MapTag writeSave() {
        if(this.assignments == null) return null;
        if(this.isProjecting()) throw new IllegalStateException("Cannot save a projected story roster");
        this.requireState(this.game);
        final MapTag tag = new MapTag();
        tag.set("version", new IntTag(FORMAT_VERSION));
        tag.set("policy", new StringTag(this.campaignPolicy));
        tag.set("recruited", new IntTag(this.recruited));
        tag.set("initialized", new IntTag(this.initialized));
        tag.set("retired", new IntTag(this.retired));
        final ListTag roles = new ListTag();
        tag.set("roles", roles);
        for(int role = 0; role < CHARACTER_COUNT; role++) {
            final MapTag entry = new MapTag();
            entry.set("character", new IntTag(this.assignments[role]));
            entry.set("template", new RegistryIdTag(this.storyCharacters.get(role).template));
            final MapTag character = new MapTag();
            this.storyCharacters.get(role).template.serialize(this.storyCharacters.get(role), character);
            entry.set("story", character);
            roles.add(entry);
        }
        return tag;
    }

    public void readSave(final MapTag tag) {
        if(tag == null) {
            if(this.configured()) throw new IllegalStateException("This save has no recruitment mapping; start a new campaign for story recruitment settings");
            return;
        }
        if(this.game == null) throw new IllegalStateException("Recruitment save loaded before game state");
        if(this.isProjecting()) throw new IllegalStateException("Cannot load recruitment state during a script projection");
        if(tag.get("version").asInt().get() != FORMAT_VERSION) throw new IllegalStateException("Unsupported recruitment save version");
        final ListTag roles = tag.get("roles").asList();
        final int[] assignments = new int[roles.size()];
        for(int role = 0; role < assignments.length; role++) assignments[role] = roles.get(role).asMap().get("character").asInt().get();
        this.validateAssignments(assignments, this.game.charData_32c.size());
        final String policy = tag.get("policy").asString().get();
        if(!this.policy().equals(policy)) {
            throw new IllegalStateException("Recruitment settings or seed differ from this save; restore the campaign settings or start a new campaign");
        }
        final int recruited = tag.get("recruited").asInt().get();
        final int initialized = tag.get("initialized").asInt().get();
        final int retired = tag.get("retired").asInt().get();
        if(((recruited | initialized | retired) & ~0x1ff) != 0 || (recruited & ~initialized) != 0
            || (retired & ~((1 << 1) | (1 << 2))) != 0 || (retired & ~recruited) != 0) {
            throw new IllegalStateException("Invalid recruitment progression in save");
        }
        final List<CharacterData2c> storyCharacters = new ArrayList<>();
        for(int role = 0; role < CHARACTER_COUNT; role++) {
            final MapTag entry = roles.get(role).asMap();
            final var template = this.game.charData_32c.get(role).template;
            if(!template.getRegistryId().equals(entry.get("template").asRegistryId().get())) {
                throw new IllegalStateException("Recruitment character order changed at story position " + role);
            }
            storyCharacters.add(template.deserialize(entry.get("story").asMap()).make(this.game));
        }
        this.campaignPolicy = policy;
        this.assignments = assignments;
        this.gameplayCharacters.clear();
        this.gameplayCharacters.addAll(this.game.charData_32c);
        this.storyCharacters.clear();
        this.storyCharacters.addAll(storyCharacters);
        this.recruited = recruited;
        this.initialized = initialized;
        this.retired = retired;
        this.publishAvailability();
    }
}
