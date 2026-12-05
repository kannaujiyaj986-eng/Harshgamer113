package com.example.data.repository

import kotlinx.coroutines.delay

/**
 * Abstraction for Harshgamer113 AI Studio generation.
 * Live Gemini inference requires Firebase AI Logic; when Firebase is not enabled,
 * [PlaceholderAiRepository] supplies clearly labeled sample creator responses.
 */
interface AiRepository {
    val isLiveGeminiEnabled: Boolean
    suspend fun generateStudioIdeas(prompt: String, category: String): Result<String>
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun generateStudioIdeas(prompt: String, category: String): Result<String> {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your question or video topic."))
        }
        delay(300)
        val sampleBody = when (category) {
            "Video Script" -> buildString {
                appendLine("[Sample Placeholder Response — Enable Firebase AI Logic for Live Gemini]")
                appendLine()
                appendLine("Video Topic: \"$trimmed\"")
                appendLine("• 0:00–0:05 (Hook): \"Wait till the final 1v4 clutch in this match — nobody expected that!\"")
                appendLine("• 0:05–0:35 (Main Part): Show crisp gameplay clips with sensitivity/HUD overlay and explain key movement steps.")
                appendLine("• 0:35–0:50 (Outro & CTA): \"Comment your device name for custom sensitivity & subscribe to Harshgamer113!\"")
                appendLine("• Tags: #harshgamer113 #gaming #shorts #clutch #tutorial")
            }
            "Video Titles" -> buildString {
                appendLine("[Sample Placeholder Response — Enable Firebase AI Logic for Live Gemini]")
                appendLine()
                appendLine("Topic: \"$trimmed\"")
                appendLine("1. \"ZERO RECOIL 4-FINGER GYRO! New Season Settings | Harshgamer113\"")
                appendLine("2. \"1v4 CLUTCH at Final Zone! Why Everyone Copies This Setup\"")
                appendLine("3. \"I Tested Pro Custom Scrims at 120 FPS — Insane Comeback!\"")
                appendLine("• SEO Description: Watch full breakdown, settings & squad tips on Harshgamer113.")
            }
            "Training Drill" -> buildString {
                appendLine("[Sample Placeholder Response — Enable Firebase AI Logic for Live Gemini]")
                appendLine()
                appendLine("Focus: \"$trimmed\"")
                appendLine("• Warmup (5 min): 40m spray transfer between 3 targets without attachments.")
                appendLine("• Close Range (8 min): Crouch-jiggle hipfire tracking + pre-aim head height.")
                appendLine("• Match Ready (5 min): 1 TDM / Clash Squad match focusing on quick peek timing.")
            }
            "Thumbnail Hook" -> buildString {
                appendLine("[Sample Placeholder Response — Enable Firebase AI Logic for Live Gemini]")
                appendLine()
                appendLine("Concept: \"$trimmed\"")
                appendLine("• Top Badge: \"NEW SECRET TRICK\"")
                appendLine("• Bold Text (2 words max): \"LASER AIM!\"")
                appendLine("• Visual: High-contrast glow + headshot crosshair zoom on main character.")
            }
            "Squad Strategy" -> buildString {
                appendLine("[Sample Placeholder Response — Enable Firebase AI Logic for Live Gemini]")
                appendLine()
                appendLine("Match Plan: \"$trimmed\"")
                appendLine("• Drop Strategy: Secure high-ground compound first and designate 1 scout.")
                appendLine("• Loadout Pick: Primary AR + Close-range SMG/Shotgun + Gloo/Smokes.")
                appendLine("• Rotation: Move 45s before zone closes and hold edge cover together.")
            }
            else -> buildString {
                appendLine("[Sample Placeholder Response — Enable Firebase AI Logic for Live Gemini]")
                appendLine()
                appendLine("Question: \"$trimmed\"")
                appendLine("• Quick Answer: Break your video or gameplay goal into a clear 3-second hook, high-energy action, and clean callout.")
                appendLine("• Pro Tip: Use Shorts (vertical 9:16, under 45s) for clutches/headshots and 16:9 videos for full guides.")
                appendLine("• Next Step: Connect Firebase AI Logic when ready to unlock live, custom Gemini answers for any question.")
            }
        }
        return Result.success(sampleBody.trim())
    }
}
