package com.isworkshop.gruereborn.config;

import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.difficulty.DifficultyPreset;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GrueConfig {
    private static final Path CONFIG_PATH = Path.of("config", "grue-reborn.properties");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CONFIG_LAYOUT = "# Config layout: 3";
    private static final Pattern DIMENSION_BLOCK_START = Pattern.compile(
            "\\s*(dimension_whitelist|dimension_blacklist)\\s*[:=]\\s*\\[\\s*"
    );
    private static final String DEFAULT_DIMENSION_WHITELIST = "minecraft:overworld";
    private static final int DEFAULT_ACTIVATION_MAX_Y = 64;

    private static volatile DimensionRules dimensionRules = new DimensionRules(
            Set.of(CompatActions.resourceId("minecraft", "overworld")), false, Set.of(), DEFAULT_ACTIVATION_MAX_Y
    );
    private static volatile int triggerLightLevel = 2;
    private static volatile int safeLightLevel = 4;
    private static volatile int uneasyDelayTicks = 200;
    private static volatile int watchedDelayTicks = 400;
    private static volatile int huntedDelayTicks = 600;
    private static volatile int spawnDelayTicks = 800;
    private static volatile double spawnMinDistance = 8.0D;
    private static volatile double spawnMaxDistance = 16.0D;
    private static volatile double killDistance = 2.6D;
    private static volatile boolean showPhaseWarnings = true;
    private static volatile boolean ambientTextCues = true;
    private static volatile int cueMinIntervalTicks = 100;
    private static volatile int cueMaxIntervalTicks = 220;
    private static volatile boolean ambientSounds = true;
    private static volatile int ambientSoundMinIntervalTicks = 80;
    private static volatile int ambientSoundMaxIntervalTicks = 180;
    private static volatile boolean manifestations = true;
    private static volatile int manifestationMinIntervalTicks = 140;
    private static volatile int manifestationMaxIntervalTicks = 300;
    private static volatile int manifestationMinDurationTicks = 15;
    private static volatile int manifestationMaxDurationTicks = 35;
    private static volatile double manifestationMinDistance = 9.0D;
    private static volatile double manifestationMaxDistance = 18.0D;
    private static volatile boolean shadowVisuals = true;
    private static volatile boolean glowingEyes = true;
    private static volatile int realParticleDensity = 18;
    private static volatile int manifestationParticleDensity = 11;
    private static volatile int dissolveParticleCount = 38;
    private static volatile boolean gazeFreezeEnabled = true;
    private static volatile double gazeFreezeDotThreshold = 0.965D;
    private static volatile double stalkStepDistance = 0.16D;
    private static volatile double rushStepDistance = 0.38D;
    private static volatile double rushDistance = 6.0D;
    private static volatile int repositionMinIntervalTicks = 50;
    private static volatile int repositionMaxIntervalTicks = 100;
    private static volatile double repositionMinDistance = 7.0D;
    private static volatile double repositionMaxDistance = 13.0D;
    private static volatile boolean behaviorProfilesEnabled = true;
    private static volatile int stalkerWeight = 45;
    private static volatile int hunterWeight = 30;
    private static volatile int watcherWeight = 25;
    private static volatile double stalkerSpeedMultiplier = 0.80D;
    private static volatile double hunterSpeedMultiplier = 1.30D;
    private static volatile double watcherSpeedMultiplier = 0.60D;
    private static volatile double stalkerRushDistanceMultiplier = 0.90D;
    private static volatile double hunterRushDistanceMultiplier = 1.25D;
    private static volatile double watcherRushDistanceMultiplier = 0.75D;
    private static volatile double stalkerRepositionIntervalMultiplier = 0.70D;
    private static volatile double hunterRepositionIntervalMultiplier = 1.00D;
    private static volatile double watcherRepositionIntervalMultiplier = 1.45D;
    private static volatile boolean adaptiveHuntEnabled = true;
    private static volatile int adaptationMinSamples = 20;
    private static volatile double torchAwarenessRatio = 0.45D;
    private static volatile double lookBackAwarenessRatio = 0.30D;
    private static volatile double straightEscapeRatio = 0.72D;
    private static volatile double torchPatienceSpeedMultiplier = 0.30D;
    private static volatile double torchReleaseSpeedMultiplier = 1.12D;
    private static volatile double lookBackRepositionIntervalMultiplier = 0.75D;
    private static volatile double straightRunnerRepositionIntervalMultiplier = 0.85D;
    private static volatile double interceptLeadDistance = 6.0D;
    private static volatile double interceptLateralDistance = 3.0D;
    private static volatile double sideRepositionYawSpreadDegrees = 30.0D;
    private static volatile boolean antiCheeseEnabled = true;
    private static volatile int antiCheeseMinSamples = 24;
    private static volatile double lightEdgeCampRatio = 0.60D;
    private static volatile double pillarRatio = 0.55D;
    private static volatile double confinedRatio = 0.65D;
    private static volatile double antiCheeseSpeedMultiplier = 1.18D;
    private static volatile double antiCheeseRepositionIntervalMultiplier = 0.62D;
    private static volatile double antiCheeseSideBiasDegrees = 55.0D;
    private static volatile double antiCheesePressureReach = 5.5D;
    private static volatile boolean captureSequenceEnabled = true;
    private static volatile int captureKillDelayTicks = 18;
    private static volatile int captureDarknessTicks = 26;
    private static volatile int captureWhisperTick = 6;
    private static volatile boolean affectCreativePlayers = false;
    private static volatile boolean affectSpectators = false;
    private static volatile DifficultyPreset difficultyPreset = DifficultyPreset.CLASSIC;
    private static volatile boolean multiplayerScalingEnabled = true;
    private static volatile double multiplayerPressureRadius = 24.0D;
    private static volatile double multiplayerSpeedPerExtraPlayer = 0.05D;
    private static volatile double multiplayerMaxSpeedMultiplier = 1.20D;
    private static volatile double multiplayerRepositionReductionPerExtraPlayer = 0.06D;
    private static volatile double multiplayerMinRepositionMultiplier = 0.72D;
    private static volatile boolean multiplayerAlliesCanFreezeGrue = true;
    private static volatile boolean phaseOverlayEnabled = true;
    private static volatile List<String> overlayUneasyMessages = List.of(
            "THE DARKNESS IS LISTENING.",
            "SOMETHING STIRS IN THE DARK."
    );
    private static volatile List<String> overlayWatchedMessages = List.of(
            "YOU ARE NOT ALONE.",
            "SOMETHING IS WATCHING YOU."
    );
    private static volatile List<String> overlayHuntedMessages = List.of(
            "DON'T TURN AROUND.",
            "IT IS GETTING CLOSER."
    );
    private static volatile List<String> overlayGrueMessages = List.of(
            "IT FOUND YOU.",
            "RUN TO THE LIGHT."
    );
    private static volatile int overlayDurationTicks = 60;
    private static volatile int overlayFadeInTicks = 10;
    private static volatile int overlayFadeOutTicks = 16;
    private static volatile double overlayScale = 1.30D;
    private static volatile double overlayShakeStrength = 1.50D;
    private static volatile int overlayVerticalOffset = -18;
    private static volatile int overlayTextColor = 0xE8E8E8;
    private static volatile int overlayPanelAlpha = 52;
    private static volatile List<String> deathMessages = List.of(
            "{player} was killed by Grue!",
            "The darkness claimed {player}.",
            "{player} should have stayed in the light."
    );

    private GrueConfig() {
    }

    public static synchronized void load() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String current = readConfigText();
            Properties properties = new Properties();
            properties.load(new StringReader(normalizeDimensionBlocks(current)));

            if (current.lines().noneMatch(CONFIG_LAYOUT::equals)) {
                writeDocumentedConfig(properties);
            }

            String whitelist = stripDimensionBrackets(properties.getProperty("dimension_whitelist", DEFAULT_DIMENSION_WHITELIST));
            dimensionRules = new DimensionRules(
                    readDimensionList(whitelist, "dimension_whitelist"),
                    whitelist.isBlank(),
                    readDimensionList(stripDimensionBrackets(properties.getProperty("dimension_blacklist", "")), "dimension_blacklist"),
                    readInt(properties, "activation_max_y", DEFAULT_ACTIVATION_MAX_Y)
            );

            triggerLightLevel = clampInt(readInt(properties, "trigger_light_level", 2), 0, 14);
            safeLightLevel = clampInt(readInt(properties, "safe_light_level", 4), triggerLightLevel + 1, 15);
            uneasyDelayTicks = Math.max(20, readInt(properties, "uneasy_delay_ticks", 200));
            watchedDelayTicks = Math.max(uneasyDelayTicks, readInt(properties, "watched_delay_ticks", 400));
            huntedDelayTicks = Math.max(watchedDelayTicks, readInt(properties, "hunted_delay_ticks", 600));
            spawnDelayTicks = Math.max(huntedDelayTicks, readInt(properties, "spawn_delay_ticks", 800));
            spawnMinDistance = clampDouble(readDouble(properties, "spawn_min_distance", 8.0D), 3.0D, 64.0D);
            spawnMaxDistance = clampDouble(readDouble(properties, "spawn_max_distance", 16.0D), spawnMinDistance, 96.0D);
            killDistance = clampDouble(readDouble(properties, "kill_distance", 2.6D), 0.5D, 8.0D);
            showPhaseWarnings = readBoolean(properties, "show_phase_warnings", true);
            phaseOverlayEnabled = readBoolean(properties, "phase_overlay_enabled", true);
            overlayUneasyMessages = readMessageList(properties.getProperty("overlay_uneasy_messages"), List.of("THE DARKNESS IS LISTENING.", "SOMETHING STIRS IN THE DARK."));
            overlayWatchedMessages = readMessageList(properties.getProperty("overlay_watched_messages"), List.of("YOU ARE NOT ALONE.", "SOMETHING IS WATCHING YOU."));
            overlayHuntedMessages = readMessageList(properties.getProperty("overlay_hunted_messages"), List.of("DON'T TURN AROUND.", "IT IS GETTING CLOSER."));
            overlayGrueMessages = readMessageList(properties.getProperty("overlay_grue_messages"), List.of("IT FOUND YOU.", "RUN TO THE LIGHT."));
            overlayDurationTicks = clampInt(readInt(properties, "overlay_duration_ticks", 60), 10, 240);
            overlayFadeInTicks = clampInt(readInt(properties, "overlay_fade_in_ticks", 10), 0, overlayDurationTicks - 1);
            overlayFadeOutTicks = clampInt(readInt(properties, "overlay_fade_out_ticks", 16), 0, overlayDurationTicks - overlayFadeInTicks);
            overlayScale = clampDouble(readDouble(properties, "overlay_scale", 1.30D), 0.50D, 3.0D);
            overlayShakeStrength = clampDouble(readDouble(properties, "overlay_shake_strength", 1.50D), 0.0D, 8.0D);
            overlayVerticalOffset = clampInt(readInt(properties, "overlay_vertical_offset", -18), -240, 240);
            overlayTextColor = readRgb(properties, "overlay_text_color", 0xE8E8E8);
            overlayPanelAlpha = clampInt(readInt(properties, "overlay_panel_alpha", 52), 0, 200);
            ambientTextCues = readBoolean(properties, "ambient_text_cues", true);
            cueMinIntervalTicks = Math.max(20, readInt(properties, "cue_min_interval_ticks", 100));
            cueMaxIntervalTicks = Math.max(cueMinIntervalTicks, readInt(properties, "cue_max_interval_ticks", 220));
            ambientSounds = readBoolean(properties, "ambient_sounds", true);
            ambientSoundMinIntervalTicks = Math.max(20, readInt(properties, "ambient_sound_min_interval_ticks", 80));
            ambientSoundMaxIntervalTicks = Math.max(ambientSoundMinIntervalTicks, readInt(properties, "ambient_sound_max_interval_ticks", 180));
            manifestations = readBoolean(properties, "manifestations", true);
            manifestationMinIntervalTicks = Math.max(40, readInt(properties, "manifestation_min_interval_ticks", 140));
            manifestationMaxIntervalTicks = Math.max(manifestationMinIntervalTicks, readInt(properties, "manifestation_max_interval_ticks", 300));
            manifestationMinDurationTicks = Math.max(5, readInt(properties, "manifestation_min_duration_ticks", 15));
            manifestationMaxDurationTicks = Math.max(manifestationMinDurationTicks, readInt(properties, "manifestation_max_duration_ticks", 35));
            manifestationMinDistance = clampDouble(readDouble(properties, "manifestation_min_distance", 9.0D), 4.0D, 64.0D);
            manifestationMaxDistance = clampDouble(readDouble(properties, "manifestation_max_distance", 18.0D), manifestationMinDistance, 96.0D);
            shadowVisuals = readBoolean(properties, "shadow_visuals", true);
            glowingEyes = readBoolean(properties, "glowing_eyes", true);
            realParticleDensity = clampInt(readInt(properties, "real_particle_density", 18), 3, 60);
            manifestationParticleDensity = clampInt(readInt(properties, "manifestation_particle_density", 11), 2, 40);
            dissolveParticleCount = clampInt(readInt(properties, "dissolve_particle_count", 38), 4, 120);
            gazeFreezeEnabled = readBoolean(properties, "gaze_freeze_enabled", true);
            gazeFreezeDotThreshold = clampDouble(readDouble(properties, "gaze_freeze_dot_threshold", 0.965D), 0.70D, 0.9999D);
            stalkStepDistance = clampDouble(readDouble(properties, "stalk_step_distance", 0.16D), 0.05D, 3.0D);
            rushStepDistance = clampDouble(readDouble(properties, "rush_step_distance", 0.38D), stalkStepDistance, 5.0D);
            rushDistance = clampDouble(readDouble(properties, "rush_distance", 6.0D), killDistance + 0.25D, 20.0D);
            repositionMinIntervalTicks = Math.max(20, readInt(properties, "reposition_min_interval_ticks", 50));
            repositionMaxIntervalTicks = Math.max(repositionMinIntervalTicks, readInt(properties, "reposition_max_interval_ticks", 100));
            repositionMinDistance = clampDouble(readDouble(properties, "reposition_min_distance", 7.0D), 3.0D, 48.0D);
            repositionMaxDistance = clampDouble(readDouble(properties, "reposition_max_distance", 13.0D), repositionMinDistance, 64.0D);
            behaviorProfilesEnabled = readBoolean(properties, "behavior_profiles_enabled", true);
            stalkerWeight = clampInt(readInt(properties, "stalker_weight", 45), 0, 1000);
            hunterWeight = clampInt(readInt(properties, "hunter_weight", 30), 0, 1000);
            watcherWeight = clampInt(readInt(properties, "watcher_weight", 25), 0, 1000);
            stalkerSpeedMultiplier = clampDouble(readDouble(properties, "stalker_speed_multiplier", 0.80D), 0.10D, 3.0D);
            hunterSpeedMultiplier = clampDouble(readDouble(properties, "hunter_speed_multiplier", 1.30D), 0.10D, 3.0D);
            watcherSpeedMultiplier = clampDouble(readDouble(properties, "watcher_speed_multiplier", 0.60D), 0.10D, 3.0D);
            stalkerRushDistanceMultiplier = clampDouble(readDouble(properties, "stalker_rush_distance_multiplier", 0.90D), 0.25D, 2.0D);
            hunterRushDistanceMultiplier = clampDouble(readDouble(properties, "hunter_rush_distance_multiplier", 1.25D), 0.25D, 2.0D);
            watcherRushDistanceMultiplier = clampDouble(readDouble(properties, "watcher_rush_distance_multiplier", 0.75D), 0.25D, 2.0D);
            stalkerRepositionIntervalMultiplier = clampDouble(readDouble(properties, "stalker_reposition_interval_multiplier", 0.70D), 0.25D, 3.0D);
            hunterRepositionIntervalMultiplier = clampDouble(readDouble(properties, "hunter_reposition_interval_multiplier", 1.00D), 0.25D, 3.0D);
            watcherRepositionIntervalMultiplier = clampDouble(readDouble(properties, "watcher_reposition_interval_multiplier", 1.45D), 0.25D, 3.0D);
            adaptiveHuntEnabled = readBoolean(properties, "adaptive_hunt_enabled", true);
            adaptationMinSamples = clampInt(readInt(properties, "adaptation_min_samples", 20), 5, 200);
            torchAwarenessRatio = clampDouble(readDouble(properties, "torch_awareness_ratio", 0.45D), 0.05D, 1.0D);
            lookBackAwarenessRatio = clampDouble(readDouble(properties, "look_back_awareness_ratio", 0.30D), 0.05D, 1.0D);
            straightEscapeRatio = clampDouble(readDouble(properties, "straight_escape_ratio", 0.72D), 0.20D, 1.0D);
            torchPatienceSpeedMultiplier = clampDouble(readDouble(properties, "torch_patience_speed_multiplier", 0.30D), 0.0D, 1.0D);
            torchReleaseSpeedMultiplier = clampDouble(readDouble(properties, "torch_release_speed_multiplier", 1.12D), 1.0D, 2.5D);
            lookBackRepositionIntervalMultiplier = clampDouble(readDouble(properties, "look_back_reposition_interval_multiplier", 0.75D), 0.25D, 2.0D);
            straightRunnerRepositionIntervalMultiplier = clampDouble(readDouble(properties, "straight_runner_reposition_interval_multiplier", 0.85D), 0.25D, 2.0D);
            interceptLeadDistance = clampDouble(readDouble(properties, "intercept_lead_distance", 6.0D), 2.0D, 20.0D);
            interceptLateralDistance = clampDouble(readDouble(properties, "intercept_lateral_distance", 3.0D), 0.0D, 12.0D);
            sideRepositionYawSpreadDegrees = clampDouble(readDouble(properties, "side_reposition_yaw_spread_degrees", 30.0D), 0.0D, 70.0D);
            antiCheeseEnabled = readBoolean(properties, "anti_cheese_enabled", true);
            antiCheeseMinSamples = clampInt(readInt(properties, "anti_cheese_min_samples", 24), 8, 240);
            lightEdgeCampRatio = clampDouble(readDouble(properties, "light_edge_camp_ratio", 0.60D), 0.10D, 1.0D);
            pillarRatio = clampDouble(readDouble(properties, "pillar_ratio", 0.55D), 0.10D, 1.0D);
            confinedRatio = clampDouble(readDouble(properties, "confined_ratio", 0.65D), 0.10D, 1.0D);
            antiCheeseSpeedMultiplier = clampDouble(readDouble(properties, "anti_cheese_speed_multiplier", 1.18D), 1.0D, 2.5D);
            antiCheeseRepositionIntervalMultiplier = clampDouble(readDouble(properties, "anti_cheese_reposition_interval_multiplier", 0.62D), 0.20D, 1.0D);
            antiCheeseSideBiasDegrees = clampDouble(readDouble(properties, "anti_cheese_side_bias_degrees", 55.0D), 15.0D, 80.0D);
            antiCheesePressureReach = clampDouble(readDouble(properties, "anti_cheese_pressure_reach", 5.5D), killDistance, 8.0D);
            captureSequenceEnabled = readBoolean(properties, "capture_sequence_enabled", true);
            captureKillDelayTicks = clampInt(readInt(properties, "capture_kill_delay_ticks", 18), 4, 80);
            captureDarknessTicks = clampInt(readInt(properties, "capture_darkness_ticks", 26), captureKillDelayTicks, 120);
            captureWhisperTick = clampInt(readInt(properties, "capture_whisper_tick", 6), 0, captureKillDelayTicks - 1);
            affectCreativePlayers = readBoolean(properties, "affect_creative_players", false);
            affectSpectators = readBoolean(properties, "affect_spectators", false);
            difficultyPreset = DifficultyPreset.parse(properties.getProperty("difficulty_preset", "CLASSIC"));
            multiplayerScalingEnabled = readBoolean(properties, "multiplayer_scaling_enabled", true);
            multiplayerPressureRadius = clampDouble(readDouble(properties, "multiplayer_pressure_radius", 24.0D), 4.0D, 96.0D);
            multiplayerSpeedPerExtraPlayer = clampDouble(readDouble(properties, "multiplayer_speed_per_extra_player", 0.05D), 0.0D, 0.25D);
            multiplayerMaxSpeedMultiplier = clampDouble(readDouble(properties, "multiplayer_max_speed_multiplier", 1.20D), 1.0D, 2.0D);
            multiplayerRepositionReductionPerExtraPlayer = clampDouble(readDouble(properties, "multiplayer_reposition_reduction_per_extra_player", 0.06D), 0.0D, 0.25D);
            multiplayerMinRepositionMultiplier = clampDouble(readDouble(properties, "multiplayer_min_reposition_multiplier", 0.72D), 0.25D, 1.0D);
            multiplayerAlliesCanFreezeGrue = readBoolean(properties, "multiplayer_allies_can_freeze_grue", true);
            deathMessages = readDeathMessages(properties.getProperty(
                    "death_messages",
                    "{player} was killed by Grue!|The darkness claimed {player}.|{player} should have stayed in the light."
            ));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load Grue Reborn config: " + CONFIG_PATH, exception);
        }
    }

    private static String readConfigText() throws IOException {
        if (Files.notExists(CONFIG_PATH)) {
            return "";
        }
        try {
            return Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
        } catch (MalformedInputException ignored) {
            return Files.readString(CONFIG_PATH, StandardCharsets.ISO_8859_1);
        }
    }

    private static String normalizeDimensionBlocks(String config) throws IOException {
        StringBuilder normalized = new StringBuilder(config.length());
        StringBuilder dimensions = new StringBuilder();
        String dimensionKey = null;
        boolean continuedProperty = false;
        for (String line : config.lines().toList()) {
            String trimmed = line.strip();
            if (dimensionKey != null) {
                if (trimmed.equals("]")) {
                    normalized.append(dimensionKey).append('=').append(escapePropertyValue(dimensions.toString())).append('\n');
                    dimensions.setLength(0);
                    dimensionKey = null;
                } else if (!trimmed.isEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("!")) {
                    if (trimmed.indexOf('=') >= 0 || trimmed.indexOf('[') >= 0 || trimmed.indexOf(']') >= 0) {
                        throw new IOException("Expected a dimension ID or closing ] in " + dimensionKey);
                    }
                    if (!dimensions.isEmpty() && dimensions.charAt(dimensions.length() - 1) != ',') {
                        dimensions.append(',');
                    }
                    dimensions.append(trimmed);
                }
                continue;
            }

            Matcher start = DIMENSION_BLOCK_START.matcher(line);
            if (!continuedProperty && start.matches()) {
                dimensionKey = start.group(1);
                continue;
            }
            normalized.append(line).append('\n');
            boolean comment = !continuedProperty && (trimmed.startsWith("#") || trimmed.startsWith("!"));
            int end = line.length();
            while (end > 0 && line.charAt(end - 1) == '\\') {
                end--;
            }
            continuedProperty = !comment && (line.length() - end) % 2 != 0;
        }
        if (dimensionKey != null) {
            throw new IOException("Missing closing ] in " + dimensionKey);
        }
        return normalized.toString();
    }

    private static void writeDocumentedConfig(Properties existingProperties) throws IOException {
        Properties properties = new Properties();
        properties.putAll(existingProperties);
        StringBuilder config = new StringBuilder(8192);
        config.append("# Grue Reborn configuration\n");
        config.append(CONFIG_LAYOUT).append('\n');
        config.append("# Time values are Minecraft ticks unless stated otherwise. 20 ticks = 1 second.\n");
        config.append("# Changes take effect the next time the configuration is loaded/server is restarted.\n\n");

        section(config, "Activation: dimensions, height and game modes");
        dimensionEntry(config, properties, "dimension_whitelist", DEFAULT_DIMENSION_WHITELIST,
                "Allowed dimension IDs, one per line. An empty list allows all dimensions except those on the blacklist.");
        dimensionEntry(config, properties, "dimension_blacklist", "",
                "Blocked dimension IDs, one per line. An entry here always overrides the whitelist.");
        entry(config, properties, "activation_max_y", Integer.toString(DEFAULT_ACTIVATION_MAX_Y), "Grue is active only when the player's feet are strictly below this Y. Negative Y values are supported.");
        entry(config, properties, "affect_creative_players", "false", "If true, Creative-mode players can trigger and be hunted by Grue. Useful for testing; false is recommended for normal play.");
        entry(config, properties, "affect_spectators", "false", "If true, Spectator-mode players can participate in the darkness system. Keeping this false is strongly recommended.");

        section(config, "Difficulty preset");
        entry(config, properties, "difficulty_preset", "CLASSIC", "Difficulty preset: CASUAL, CLASSIC, HORROR, NIGHTMARE or CUSTOM. CUSTOM keeps the raw values below without preset scaling.");

        section(config, "Light and threat progression");
        entry(config, properties, "trigger_light_level", "2", "Maximum local light level at which the darkness timer begins to build. Lower values require deeper darkness.");
        entry(config, properties, "safe_light_level", "4", "Light level at or above which the player is considered safe and the active Grue is removed. Must be higher than trigger_light_level.");
        entry(config, properties, "uneasy_delay_ticks", "200", "Darkness time before entering the UNEASY phase and beginning the first warning effects.");
        entry(config, properties, "watched_delay_ticks", "400", "Darkness time before entering the WATCHED phase.");
        entry(config, properties, "hunted_delay_ticks", "600", "Darkness time before entering the HUNTED phase.");
        entry(config, properties, "spawn_delay_ticks", "800", "Darkness time before the real Grue is allowed to spawn.");

        section(config, "Spawn and capture range");
        entry(config, properties, "spawn_min_distance", "8.0", "Minimum spawn distance from the hunted player, in blocks.");
        entry(config, properties, "spawn_max_distance", "16.0", "Maximum spawn distance from the hunted player, in blocks.");
        entry(config, properties, "kill_distance", "2.6", "Distance in blocks at which the Grue starts the capture/kill sequence.");

        entry(config, properties, "show_phase_warnings", "true", "Show phase-change warning messages to the hunted player. This is the master switch for the phase overlay/fallback warning.");

        section(config, "Phase HUD overlay");
        entry(config, properties, "phase_overlay_enabled", "true", "Use the cinematic center-screen HUD overlay for phase changes. If false, the mod falls back to the small vanilla action-bar warning.");
        entry(config, properties, "overlay_uneasy_messages", "THE DARKNESS IS LISTENING.|SOMETHING STIRS IN THE DARK.", "Random UNEASY overlay messages. Separate entries with |. One entry disables random variation.");
        entry(config, properties, "overlay_watched_messages", "YOU ARE NOT ALONE.|SOMETHING IS WATCHING YOU.", "Random WATCHED overlay messages. Separate entries with |.");
        entry(config, properties, "overlay_hunted_messages", "DON'T TURN AROUND.|IT IS GETTING CLOSER.", "Random HUNTED overlay messages. Separate entries with |.");
        entry(config, properties, "overlay_grue_messages", "IT FOUND YOU.|RUN TO THE LIGHT.", "Random messages shown when the GRUE phase begins.");
        entry(config, properties, "overlay_duration_ticks", "60", "Total overlay lifetime in ticks. 60 ticks is 3 seconds.");
        entry(config, properties, "overlay_fade_in_ticks", "10", "Fade-in duration in ticks.");
        entry(config, properties, "overlay_fade_out_ticks", "16", "Fade-out duration in ticks.");
        entry(config, properties, "overlay_scale", "1.30", "Text scale multiplier. 1.0 is normal Minecraft GUI text size.");
        entry(config, properties, "overlay_shake_strength", "1.50", "Maximum shake displacement in GUI pixels. UNEASY/WATCHED use reduced fractions; HUNTED/GRUE use the strongest shake.");
        entry(config, properties, "overlay_vertical_offset", "-18", "Vertical offset from exact screen center in GUI pixels. Negative moves the overlay upward.");
        entry(config, properties, "overlay_text_color", "E8E8E8", "Overlay RGB text color in hexadecimal without #, for example E8E8E8 or FF4040.");
        entry(config, properties, "overlay_panel_alpha", "52", "Opacity of the subtle black panel behind the overlay text, from 0 (disabled) to 200.");

        section(config, "Warnings and ambience");
        entry(config, properties, "ambient_text_cues", "true", "Enable intermittent horror text cues while the threat escalates. With phase_overlay_enabled=true these also use the center-screen overlay; otherwise they use the action bar.");
        entry(config, properties, "cue_min_interval_ticks", "100", "Minimum delay between ambient text cues.");
        entry(config, properties, "cue_max_interval_ticks", "220", "Maximum delay between ambient text cues.");
        entry(config, properties, "ambient_sounds", "true", "Enable spatial horror ambience such as footsteps, heartbeat-like cues and distorted sounds.");
        entry(config, properties, "ambient_sound_min_interval_ticks", "80", "Minimum delay between ambient sounds.");
        entry(config, properties, "ambient_sound_max_interval_ticks", "180", "Maximum delay between ambient sounds.");

        section(config, "Manifestations");
        entry(config, properties, "manifestations", "true", "Enable harmless, temporary Grue apparitions before the real hunt begins.");
        entry(config, properties, "manifestation_min_interval_ticks", "140", "Minimum delay between apparition attempts.");
        entry(config, properties, "manifestation_max_interval_ticks", "300", "Maximum delay between apparition attempts.");
        entry(config, properties, "manifestation_min_duration_ticks", "15", "Minimum lifetime of an apparition.");
        entry(config, properties, "manifestation_max_duration_ticks", "35", "Maximum lifetime of an apparition.");
        entry(config, properties, "manifestation_min_distance", "9.0", "Minimum apparition distance from the player, in blocks.");
        entry(config, properties, "manifestation_max_distance", "18.0", "Maximum apparition distance from the player, in blocks.");

        section(config, "Visual effects");
        entry(config, properties, "shadow_visuals", "true", "Enable smoke/ash shadow particles around the custom Grue model.");
        entry(config, properties, "glowing_eyes", "true", "Enable the flickering glowing eye particles on the Grue's face.");
        entry(config, properties, "real_particle_density", "18", "Approximate shadow-particle density around the real Grue. Higher values are more visually dense and more expensive.");
        entry(config, properties, "manifestation_particle_density", "11", "Approximate shadow-particle density around apparitions.");
        entry(config, properties, "dissolve_particle_count", "38", "Number of particles emitted when a Grue dissolves in safe light.");

        section(config, "Core hunt movement");
        entry(config, properties, "gaze_freeze_enabled", "true", "If true, the Grue freezes while the hunted player is directly looking at it.");
        entry(config, properties, "gaze_freeze_dot_threshold", "0.965", "How directly the player must look at the Grue to freeze it. Higher values require more precise aim.");
        entry(config, properties, "stalk_step_distance", "0.16", "Base movement step used while stalking. The hunt controller updates multiple times per second.");
        entry(config, properties, "rush_step_distance", "0.38", "Base movement step used during the final rush.");
        entry(config, properties, "rush_distance", "6.0", "Distance in blocks at which the Grue switches from stalking to rushing.");
        entry(config, properties, "reposition_min_interval_ticks", "50", "Minimum delay before the Grue may reposition around the player.");
        entry(config, properties, "reposition_max_interval_ticks", "100", "Maximum delay before the next reposition opportunity.");
        entry(config, properties, "reposition_min_distance", "7.0", "Minimum distance used when selecting a new reposition point.");
        entry(config, properties, "reposition_max_distance", "13.0", "Maximum distance used when selecting a new reposition point.");

        section(config, "Behavior profiles");
        entry(config, properties, "behavior_profiles_enabled", "true", "Enable per-hunt STALKER, HUNTER and WATCHER behavior profiles.");
        entry(config, properties, "stalker_weight", "45", "Relative chance of selecting the STALKER profile. Weights are compared with hunter_weight and watcher_weight.");
        entry(config, properties, "hunter_weight", "30", "Relative chance of selecting the HUNTER profile.");
        entry(config, properties, "watcher_weight", "25", "Relative chance of selecting the WATCHER profile.");
        entry(config, properties, "stalker_speed_multiplier", "0.80", "Movement-speed multiplier for STALKER.");
        entry(config, properties, "hunter_speed_multiplier", "1.30", "Movement-speed multiplier for HUNTER.");
        entry(config, properties, "watcher_speed_multiplier", "0.60", "Movement-speed multiplier for WATCHER.");
        entry(config, properties, "stalker_rush_distance_multiplier", "0.90", "Multiplier applied to rush_distance for STALKER.");
        entry(config, properties, "hunter_rush_distance_multiplier", "1.25", "Multiplier applied to rush_distance for HUNTER.");
        entry(config, properties, "watcher_rush_distance_multiplier", "0.75", "Multiplier applied to rush_distance for WATCHER.");
        entry(config, properties, "stalker_reposition_interval_multiplier", "0.70", "Reposition interval multiplier for STALKER. Lower values mean more frequent repositioning.");
        entry(config, properties, "hunter_reposition_interval_multiplier", "1.00", "Reposition interval multiplier for HUNTER.");
        entry(config, properties, "watcher_reposition_interval_multiplier", "1.45", "Reposition interval multiplier for WATCHER. Higher values mean less frequent repositioning.");

        section(config, "Adaptive hunt");
        entry(config, properties, "adaptive_hunt_enabled", "true", "Allow the current hunt to adapt to torch use, frequent look-backs and predictable escape directions.");
        entry(config, properties, "adaptation_min_samples", "20", "Minimum telemetry samples required before adaptive behavior can activate.");
        entry(config, properties, "torch_awareness_ratio", "0.45", "Held-torch sample ratio required for torch-aware behavior.");
        entry(config, properties, "look_back_awareness_ratio", "0.30", "Look-back sample ratio required before the Grue begins favoring side repositioning.");
        entry(config, properties, "straight_escape_ratio", "0.72", "Straight-running sample ratio required before the Grue may attempt interception.");
        entry(config, properties, "torch_patience_speed_multiplier", "0.30", "Speed multiplier while a torch-aware Grue observes the player actively holding a torch.");
        entry(config, properties, "torch_release_speed_multiplier", "1.12", "Speed multiplier after a torch-aware player stops holding the torch.");
        entry(config, properties, "look_back_reposition_interval_multiplier", "0.75", "Reposition interval multiplier when frequent look-backs are detected.");
        entry(config, properties, "straight_runner_reposition_interval_multiplier", "0.85", "Reposition interval multiplier when predictable straight-line escape is detected.");
        entry(config, properties, "intercept_lead_distance", "6.0", "How far ahead of a predictable runner the Grue tries to place an interception point.");
        entry(config, properties, "intercept_lateral_distance", "3.0", "Maximum lateral offset used for interception points.");
        entry(config, properties, "side_reposition_yaw_spread_degrees", "30.0", "Additional angular spread used when repositioning to the player's sides.");

        section(config, "Anti-cheese behavior");
        entry(config, properties, "anti_cheese_enabled", "true", "Enable responses to repeated light-edge camping, 1x1 pillaring and highly confined safe-zone tactics.");
        entry(config, properties, "anti_cheese_min_samples", "24", "Minimum samples required before a suspected anti-cheese pattern is confirmed.");
        entry(config, properties, "light_edge_camp_ratio", "0.60", "Sample ratio required to classify repeated camping on the safe-light boundary.");
        entry(config, properties, "pillar_ratio", "0.55", "Sample ratio required to classify 1x1 pillaring behavior.");
        entry(config, properties, "confined_ratio", "0.65", "Sample ratio required to classify repeated use of highly confined spaces.");
        entry(config, properties, "anti_cheese_speed_multiplier", "1.18", "Movement-speed multiplier applied after anti-cheese behavior is confirmed.");
        entry(config, properties, "anti_cheese_reposition_interval_multiplier", "0.62", "Reposition interval multiplier after anti-cheese behavior is confirmed. Lower values increase pressure.");
        entry(config, properties, "anti_cheese_side_bias_degrees", "55.0", "Side-angle bias used by anti-cheese reposition attempts.");
        entry(config, properties, "anti_cheese_pressure_reach", "5.5", "Maximum direct line-of-sight pressure reach used against confirmed pillar/confined exploits.");

        section(config, "Capture sequence");
        entry(config, properties, "capture_sequence_enabled", "true", "Enable the short horror capture sequence instead of an immediate kill at kill_distance.");
        entry(config, properties, "capture_kill_delay_ticks", "18", "Delay between capture and the final kill.");
        entry(config, properties, "capture_darkness_ticks", "26", "Duration of the Darkness effect applied during capture.");
        entry(config, properties, "capture_whisper_tick", "6", "Tick inside the capture sequence at which the secondary audio cue is played.");

        section(config, "Death messages");
        entry(config, properties, "death_messages",
                "{player} was killed by Grue!|The darkness claimed {player}.|{player} should have stayed in the light.",
                "Random death messages used when Grue kills a player. Separate entries with | and use {player} as the player-name placeholder. One entry disables random variation; an empty/invalid list falls back to the first default message.");

        section(config, "Multiplayer");
        entry(config, properties, "multiplayer_scaling_enabled", "true", "Enable bounded hunt-pressure scaling when additional players are close to the hunted player.");
        entry(config, properties, "multiplayer_pressure_radius", "24.0", "Radius in blocks used to count nearby players for multiplayer pressure.");
        entry(config, properties, "multiplayer_speed_per_extra_player", "0.05", "Additional speed multiplier added per nearby extra player.");
        entry(config, properties, "multiplayer_max_speed_multiplier", "1.20", "Hard upper limit for multiplayer speed scaling.");
        entry(config, properties, "multiplayer_reposition_reduction_per_extra_player", "0.06", "Amount by which reposition intervals are reduced per nearby extra player.");
        entry(config, properties, "multiplayer_min_reposition_multiplier", "0.72", "Hard lower limit for multiplayer reposition interval scaling.");
        entry(config, properties, "multiplayer_allies_can_freeze_grue", "true", "Allow nearby allies to freeze another player's Grue by looking directly at it. Nightmare preset overrides this behavior.");

        if (!properties.isEmpty()) {
            section(config, "Additional settings from the previous file");
            for (String key : properties.stringPropertyNames().stream().sorted().toList()) {
                String escapedKey = escapeProperty(key).replace(" ", "\\ ").replace("=", "\\=").replace(":", "\\:")
                        .replace("#", "\\#").replace("!", "\\!");
                config.append(escapedKey).append('=').append(escapePropertyValue(properties.getProperty(key))).append('\n');
            }
        }

        Path temporaryConfig = Files.createTempFile(CONFIG_PATH.getParent(), "grue-reborn-", ".tmp");
        try {
            Files.writeString(temporaryConfig, config, StandardCharsets.UTF_8);
            try {
                Files.move(temporaryConfig, CONFIG_PATH, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryConfig, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryConfig);
        }
    }

    private static void section(StringBuilder config, String title) {
        config.append("# ======================================================================\n");
        config.append("# ").append(title).append('\n');
        config.append("# ======================================================================\n\n");
    }

    private static void entry(StringBuilder config, Properties properties, String key, String fallback, String comment) {
        config.append("# ").append(comment).append('\n');
        String value = (String) properties.remove(key);
        config.append(key).append('=').append(escapePropertyValue(value == null ? fallback : value)).append("\n\n");
    }

    private static void dimensionEntry(StringBuilder config, Properties properties, String key, String fallback, String comment) {
        String value = (String) properties.remove(key);
        String raw = stripDimensionBrackets(value == null ? fallback : value);
        config.append("# ").append(comment).append('\n');
        List<String> ids = java.util.Arrays.stream(raw.split(","))
                .map(String::strip)
                .filter(id -> !id.isEmpty())
                .toList();
        if ((ids.isEmpty() && !raw.isBlank()) || ids.stream().anyMatch(id -> id.chars().anyMatch(character ->
                Character.isWhitespace(character) || "[]=#!\\".indexOf(character) >= 0))) {
            config.append(key).append('=').append(escapePropertyValue(raw)).append("\n\n");
            return;
        }
        config.append(key).append("=[");
        if (!ids.isEmpty()) {
            config.append("\n    ").append(String.join(",\n    ", ids)).append('\n');
        }
        config.append("]\n\n");
    }

    private static String escapePropertyValue(String value) {
        String escaped = escapeProperty(value);
        return escaped.startsWith(" ") ? "\\" + escaped : escaped;
    }

    private static String escapeProperty(String value) {
        return value.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r")
                .replace("\t", "\\t").replace("\f", "\\f");
    }

    private static String stripDimensionBrackets(String raw) {
        String value = raw.strip();
        return value.startsWith("[") && value.endsWith("]") ? value.substring(1, value.length() - 1).strip() : value;
    }

    private static Set<ResourceLocation> readDimensionList(String raw, String key) {
        Set<ResourceLocation> dimensions = new HashSet<>();
        for (String token : raw.split(",")) {
            String id = token.trim();
            if (id.isEmpty()) {
                continue;
            }
            ResourceLocation dimension = ResourceLocation.tryParse(id);
            if (dimension == null || dimension.getPath().isEmpty() || id.startsWith(":")) {
                LOGGER.warn("Ignoring invalid dimension ID '{}' in {}", id, key);
            } else {
                dimensions.add(dimension);
            }
        }
        return Set.copyOf(dimensions);
    }

    private static int readInt(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double readDouble(Properties properties, String key, double fallback) {
        try {
            double value = Double.parseDouble(properties.getProperty(key, Double.toString(fallback)).trim());
            return Double.isFinite(value) ? value : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value.trim());
    }


    private static List<String> readMessageList(String raw, List<String> fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }

        List<String> messages = java.util.Arrays.stream(raw.split("\\|", -1))
                .map(String::trim)
                .filter(message -> !message.isEmpty())
                .map(message -> message.length() > 160 ? message.substring(0, 160) : message)
                .limit(16)
                .toList();

        return messages.isEmpty() ? fallback : messages;
    }

    private static int readRgb(Properties properties, String key, int fallback) {
        String raw = properties.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            String value = raw.trim();
            if (value.startsWith("#")) {
                value = value.substring(1);
            }
            return Integer.parseInt(value, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static List<String> readDeathMessages(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of("{player} was killed by Grue!");
        }

        List<String> messages = java.util.Arrays.stream(raw.split("\\|", -1))
                .map(String::trim)
                .filter(message -> !message.isEmpty())
                .map(message -> message.length() > 256 ? message.substring(0, 256) : message)
                .limit(32)
                .toList();

        return messages.isEmpty() ? List.of("{player} was killed by Grue!") : messages;
    }

    public static String randomDeathMessage(String playerName) {
        List<String> messages = deathMessages;
        String template = messages.get(ThreadLocalRandom.current().nextInt(messages.size()));
        return template.replace("{player}", playerName);
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static boolean canActivateAt(ResourceLocation dimension, double playerY) {
        DimensionRules rules = dimensionRules;
        return playerY < rules.maxY()
                && !rules.blacklist().contains(dimension)
                && (rules.allowAllDimensions() || rules.whitelist().contains(dimension));
    }

    private record DimensionRules(
            Set<ResourceLocation> whitelist, boolean allowAllDimensions, Set<ResourceLocation> blacklist, int maxY
    ) {
    }

    public static int triggerLightLevel() { return triggerLightLevel; }
    public static int safeLightLevel() { return safeLightLevel; }
    public static int uneasyDelayTicks() { return uneasyDelayTicks; }
    public static int watchedDelayTicks() { return watchedDelayTicks; }
    public static int huntedDelayTicks() { return huntedDelayTicks; }
    public static int spawnDelayTicks() { return spawnDelayTicks; }
    public static double spawnMinDistance() { return spawnMinDistance; }
    public static double spawnMaxDistance() { return spawnMaxDistance; }
    public static double killDistance() { return killDistance; }
    public static boolean showPhaseWarnings() { return showPhaseWarnings; }
    public static boolean ambientTextCues() { return ambientTextCues; }
    public static int cueMinIntervalTicks() { return cueMinIntervalTicks; }
    public static int cueMaxIntervalTicks() { return cueMaxIntervalTicks; }
    public static boolean ambientSounds() { return ambientSounds; }
    public static int ambientSoundMinIntervalTicks() { return ambientSoundMinIntervalTicks; }
    public static int ambientSoundMaxIntervalTicks() { return ambientSoundMaxIntervalTicks; }
    public static boolean manifestations() { return manifestations; }
    public static int manifestationMinIntervalTicks() { return manifestationMinIntervalTicks; }
    public static int manifestationMaxIntervalTicks() { return manifestationMaxIntervalTicks; }
    public static int manifestationMinDurationTicks() { return manifestationMinDurationTicks; }
    public static int manifestationMaxDurationTicks() { return manifestationMaxDurationTicks; }
    public static double manifestationMinDistance() { return manifestationMinDistance; }
    public static double manifestationMaxDistance() { return manifestationMaxDistance; }
    public static boolean shadowVisuals() { return shadowVisuals; }
    public static boolean glowingEyes() { return glowingEyes; }
    public static int realParticleDensity() { return realParticleDensity; }
    public static int manifestationParticleDensity() { return manifestationParticleDensity; }
    public static int dissolveParticleCount() { return dissolveParticleCount; }
    public static boolean gazeFreezeEnabled() { return gazeFreezeEnabled; }
    public static double gazeFreezeDotThreshold() { return gazeFreezeDotThreshold; }
    public static double stalkStepDistance() { return stalkStepDistance; }
    public static double rushStepDistance() { return rushStepDistance; }
    public static double rushDistance() { return rushDistance; }
    public static int repositionMinIntervalTicks() { return repositionMinIntervalTicks; }
    public static int repositionMaxIntervalTicks() { return repositionMaxIntervalTicks; }
    public static double repositionMinDistance() { return repositionMinDistance; }
    public static double repositionMaxDistance() { return repositionMaxDistance; }
    public static boolean behaviorProfilesEnabled() { return behaviorProfilesEnabled; }
    public static int stalkerWeight() { return stalkerWeight; }
    public static int hunterWeight() { return hunterWeight; }
    public static int watcherWeight() { return watcherWeight; }
    public static double stalkerSpeedMultiplier() { return stalkerSpeedMultiplier; }
    public static double hunterSpeedMultiplier() { return hunterSpeedMultiplier; }
    public static double watcherSpeedMultiplier() { return watcherSpeedMultiplier; }
    public static double stalkerRushDistanceMultiplier() { return stalkerRushDistanceMultiplier; }
    public static double hunterRushDistanceMultiplier() { return hunterRushDistanceMultiplier; }
    public static double watcherRushDistanceMultiplier() { return watcherRushDistanceMultiplier; }
    public static double stalkerRepositionIntervalMultiplier() { return stalkerRepositionIntervalMultiplier; }
    public static double hunterRepositionIntervalMultiplier() { return hunterRepositionIntervalMultiplier; }
    public static double watcherRepositionIntervalMultiplier() { return watcherRepositionIntervalMultiplier; }
    public static boolean adaptiveHuntEnabled() { return adaptiveHuntEnabled; }
    public static int adaptationMinSamples() { return adaptationMinSamples; }
    public static double torchAwarenessRatio() { return torchAwarenessRatio; }
    public static double lookBackAwarenessRatio() { return lookBackAwarenessRatio; }
    public static double straightEscapeRatio() { return straightEscapeRatio; }
    public static double torchPatienceSpeedMultiplier() { return torchPatienceSpeedMultiplier; }
    public static double torchReleaseSpeedMultiplier() { return torchReleaseSpeedMultiplier; }
    public static double lookBackRepositionIntervalMultiplier() { return lookBackRepositionIntervalMultiplier; }
    public static double straightRunnerRepositionIntervalMultiplier() { return straightRunnerRepositionIntervalMultiplier; }
    public static double interceptLeadDistance() { return interceptLeadDistance; }
    public static double interceptLateralDistance() { return interceptLateralDistance; }
    public static double sideRepositionYawSpreadDegrees() { return sideRepositionYawSpreadDegrees; }
    public static boolean antiCheeseEnabled() { return antiCheeseEnabled; }
    public static int antiCheeseMinSamples() { return antiCheeseMinSamples; }
    public static double lightEdgeCampRatio() { return lightEdgeCampRatio; }
    public static double pillarRatio() { return pillarRatio; }
    public static double confinedRatio() { return confinedRatio; }
    public static double antiCheeseSpeedMultiplier() { return antiCheeseSpeedMultiplier; }
    public static double antiCheeseRepositionIntervalMultiplier() { return antiCheeseRepositionIntervalMultiplier; }
    public static double antiCheeseSideBiasDegrees() { return antiCheeseSideBiasDegrees; }
    public static double antiCheesePressureReach() { return antiCheesePressureReach; }
    public static boolean captureSequenceEnabled() { return captureSequenceEnabled; }
    public static int captureKillDelayTicks() { return captureKillDelayTicks; }
    public static int captureDarknessTicks() { return captureDarknessTicks; }
    public static int captureWhisperTick() { return captureWhisperTick; }
    public static boolean affectCreativePlayers() { return affectCreativePlayers; }
    public static boolean affectSpectators() { return affectSpectators; }
    public static DifficultyPreset difficultyPreset() { return difficultyPreset; }
    public static boolean multiplayerScalingEnabled() { return multiplayerScalingEnabled; }
    public static double multiplayerPressureRadius() { return multiplayerPressureRadius; }
    public static double multiplayerSpeedPerExtraPlayer() { return multiplayerSpeedPerExtraPlayer; }
    public static double multiplayerMaxSpeedMultiplier() { return multiplayerMaxSpeedMultiplier; }
    public static double multiplayerRepositionReductionPerExtraPlayer() { return multiplayerRepositionReductionPerExtraPlayer; }
    public static double multiplayerMinRepositionMultiplier() { return multiplayerMinRepositionMultiplier; }
    public static boolean multiplayerAlliesCanFreezeGrue() { return multiplayerAlliesCanFreezeGrue; }
    public static boolean phaseOverlayEnabled() { return phaseOverlayEnabled; }
    public static int overlayDurationTicks() { return overlayDurationTicks; }
    public static int overlayFadeInTicks() { return overlayFadeInTicks; }
    public static int overlayFadeOutTicks() { return overlayFadeOutTicks; }
    public static double overlayScale() { return overlayScale; }
    public static double overlayShakeStrength() { return overlayShakeStrength; }
    public static int overlayVerticalOffset() { return overlayVerticalOffset; }
    public static int overlayTextColor() { return overlayTextColor; }
    public static int overlayPanelAlpha() { return overlayPanelAlpha; }

    public static String randomOverlayMessage(com.isworkshop.gruereborn.darkness.ThreatPhase phase) {
        List<String> messages = switch (phase) {
            case UNEASY -> overlayUneasyMessages;
            case WATCHED -> overlayWatchedMessages;
            case HUNTED -> overlayHuntedMessages;
            case GRUE -> overlayGrueMessages;
            default -> List.of();
        };
        if (messages.isEmpty()) {
            return "";
        }
        return messages.get(ThreadLocalRandom.current().nextInt(messages.size()));
    }

    public static int effectiveUneasyDelayTicks() { return difficultyPreset.scalePhaseDelay(uneasyDelayTicks); }
    public static int effectiveWatchedDelayTicks() { return Math.max(effectiveUneasyDelayTicks(), difficultyPreset.scalePhaseDelay(watchedDelayTicks)); }
    public static int effectiveHuntedDelayTicks() { return Math.max(effectiveWatchedDelayTicks(), difficultyPreset.scalePhaseDelay(huntedDelayTicks)); }
    public static int effectiveSpawnDelayTicks() { return Math.max(effectiveHuntedDelayTicks(), difficultyPreset.scalePhaseDelay(spawnDelayTicks)); }
    public static double difficultySpeedMultiplier() { return difficultyPreset.speedMultiplier(); }
    public static double difficultyRepositionIntervalMultiplier() { return difficultyPreset.repositionIntervalMultiplier(); }
    public static double difficultyAntiCheesePressureMultiplier() { return difficultyPreset.antiCheesePressureMultiplier(); }
    public static int effectiveCaptureKillDelayTicks() { return difficultyPreset.scaleCaptureDelay(captureKillDelayTicks); }
    public static int effectiveCueMinIntervalTicks() { return difficultyPreset.scaleAmbienceInterval(cueMinIntervalTicks); }
    public static int effectiveCueMaxIntervalTicks() { return Math.max(effectiveCueMinIntervalTicks(), difficultyPreset.scaleAmbienceInterval(cueMaxIntervalTicks)); }
    public static int effectiveAmbientSoundMinIntervalTicks() { return difficultyPreset.scaleAmbienceInterval(ambientSoundMinIntervalTicks); }
    public static int effectiveAmbientSoundMaxIntervalTicks() { return Math.max(effectiveAmbientSoundMinIntervalTicks(), difficultyPreset.scaleAmbienceInterval(ambientSoundMaxIntervalTicks)); }
    public static int effectiveManifestationMinIntervalTicks() { return difficultyPreset.scaleAmbienceInterval(manifestationMinIntervalTicks); }
    public static int effectiveManifestationMaxIntervalTicks() { return Math.max(effectiveManifestationMinIntervalTicks(), difficultyPreset.scaleAmbienceInterval(manifestationMaxIntervalTicks)); }
    public static boolean effectiveMultiplayerAlliesCanFreezeGrue() { return multiplayerAlliesCanFreezeGrue && difficultyPreset != DifficultyPreset.NIGHTMARE; }
}
