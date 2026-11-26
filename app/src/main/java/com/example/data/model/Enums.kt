package com.example.data.model

enum class ProjectType(val label: String) {
    NOVEL_V0("v0 Novel"),
    MANHWA_V1("v1 Manhwa"),
    VIDEO_V2("v2 Video")
}

enum class PipelineMode(val label: String) {
    V1_MANHWA("v1 Manhwa (7-Step)"),
    V2_VIDEO("v2 Video (9-Step)")
}

enum class EpisodeStatus(val label: String) {
    PREMISE("premise"),
    SCRIPT("script"),
    STORYBOARD("storyboard"),
    RENDER("render"),
    PAUSED_BUDGET("paused_budget"),
    AWAITING_APPROVAL("awaiting_approval"),
    APPROVED("approved"),
    EXPORTED("exported")
}

enum class LineKind(val label: String) {
    NARRATION("narration"),
    DIALOGUE("dialogue"),
    SFX("sfx")
}

enum class LightingMode(val label: String) {
    LIGHT("LIGHT"),
    DARK("DARK")
}

enum class CameraMotion(val label: String, val isAiPlaceholder: Boolean = false) {
    ZOOM_IN("zoom_in"),
    ZOOM_OUT("zoom_out"),
    PAN_LEFT("pan_left"),
    PAN_RIGHT("pan_right"),
    AI_VIDEO("ai_video", isAiPlaceholder = true)
}

enum class TransitionType(val label: String) {
    CUT("cut"),
    CROSSFADE("crossfade"),
    FADE_BLACK("fade_black")
}

enum class QcVerdict(val label: String) {
    PENDING("PENDING"),
    PASSED("PASSED"),
    FAILED_VALIDATION("FAILED_VALIDATION"),
    MOCK_PASSED("MOCK_PASSED")
}

enum class TextProviderOption(val label: String, val isMock: Boolean, val liveVerified: Boolean) {
    MOCK("MOCK (Deterministic Local)", true, true),
    GEMINI("Gemini Text (Opt-In)", false, false),
    OPENROUTER("OpenRouter Text (Opt-In)", false, false)
}

enum class ImageProviderOption(val label: String, val isMock: Boolean, val liveVerified: Boolean) {
    MOCK("MOCK (Procedural Gradient)", true, true),
    GEMINI_IMAGE("Gemini Image (Opt-In)", false, false),
    OPENROUTER_IMAGE("OpenRouter Image (Opt-In)", false, false)
}

enum class TtsProviderOption(val label: String, val isMock: Boolean, val liveVerified: Boolean) {
    MOCK_SILENT("MOCK TTS (Silent + Est. Duration)", true, true),
    EDGE_TTS("Microsoft Edge TTS (Free / id-ID-ArdiNeural)", false, false)
}

enum class VideoProviderOption(
    val label: String,
    val enabled: Boolean,
    val note: String
) {
    KEN_BURNS_FALLBACK(
        "Ken Burns Zoom/Pan (Fallback)",
        true,
        "Still frames animated with zoom/pan — NOT real AI video"
    ),
    VEO_DISABLED(
        "Google Veo (Not Implemented)",
        false,
        "Separate render path required — disabled"
    ),
    KLING_DISABLED(
        "Kling AI Video (Not Implemented)",
        false,
        "Separate render path required — disabled"
    ),
    WAN_DISABLED(
        "Wan Video (Not Implemented)",
        false,
        "Separate render path required — disabled"
    )
}

enum class NovelAgentRole(
    val order: Int,
    val title: String,
    val responsibility: String
) {
    STORY_ARCHITECT(1, "Story Architect", "Premise, plot structure, chapter outline"),
    WORLD_BUILDER(2, "World Builder", "Setting, rules of the world, locations"),
    CHARACTER_AGENT(3, "Character Agent", "Cast, character bibles, voices, relationships"),
    DIALOGUE_SPECIALIST(4, "Dialogue Specialist", "Dialogue, narration lines, SFX"),
    EDITOR_IN_CHIEF(5, "Editor-in-Chief", "Consistency check, quality gate, final cut")
}
