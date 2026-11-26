package com.example.data.local

import com.example.data.model.CameraMotion
import com.example.data.model.EpisodeStatus
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import com.example.data.model.ProjectType
import com.example.data.model.QcVerdict
import com.example.data.model.TransitionType

object SeedData {
    const val PROJ_GRAVE = "proj_nos_001"
    const val PROJ_GAMBIT = "proj_nos_002"
    const val PROJ_REGRESI = "proj_regresi"
    const val PROJ_ZENO = "proj_zeno"

    const val EP_REGRESI_1 = "ep_regresi_01"
    const val EP_ZENO_1 = "ep_zeno_01"

    fun projects(): List<ProjectEntity> = listOf(
        ProjectEntity(
            id = PROJ_GRAVE,
            code = "NOS-001",
            title = "Grave of Butterflies",
            creator = "Rivalism",
            type = ProjectType.NOVEL_V0,
            statusLabel = "OUTLINING",
            platform = "NovelOS Writing Room (v0)",
            progressCurrent = 0,
            progressTotal = 12,
            premise = "An archivist in a drowned sanctuary catalogs memories trapped in glass moths before the tide erases the city.",
            worldLocationsCsv = "Sanctuary Archive,Glass Pier,Bell Tower",
            styleBibleSummary = "Melancholic literary dark fantasy, rain-soaked limestone, muted brass."
        ),
        ProjectEntity(
            id = PROJ_GAMBIT,
            code = "NOS-002",
            title = "The Prisoner's Gambit",
            creator = "Rivalism",
            type = ProjectType.NOVEL_V0,
            statusLabel = "PUBLISHING",
            platform = "Fizzo",
            progressCurrent = 3,
            progressTotal = 30,
            premise = "A disgraced tactician inside an orbital penitentiary trades chess moves for faction secrets to survive 30 cycles.",
            worldLocationsCsv = "Cellblock IX,Warden Atrium,Void Walk",
            styleBibleSummary = "High-tension psychological thriller, cold steel corridors, tungsten highlights."
        ),
        ProjectEntity(
            id = PROJ_REGRESI,
            code = "V1-MANHWA",
            title = "Regresi Sang Pedang",
            creator = "Rivalism",
            type = ProjectType.MANHWA_V1,
            statusLabel = "AWAITING_APPROVAL",
            platform = "Vertical Manhwa 9:16",
            progressCurrent = 12,
            progressTotal = 12,
            premise = "Setelah dikhianati di puncak menara, pendekar Kael kembali ke sepuluh tahun lalu sebelum Gerbang Besi runtuh.",
            worldLocationsCsv = "Gerbang Besi,Menara Abu,Altar Retak,Aula Pedang",
            styleBibleSummary = "Dark fantasy vertical webtoon, ink brushwork, gold-ember accents, dramatic chiaroscuro."
        ),
        ProjectEntity(
            id = PROJ_ZENO,
            code = "V2-VIDEO",
            title = "Zeno / Achilles",
            creator = "Rivalism",
            type = ProjectType.VIDEO_V2,
            statusLabel = "AWAITING_APPROVAL",
            platform = "Narrated Video (YouTube Shorts Target)",
            progressCurrent = 6,
            progressTotal = 6,
            premise = "Paradoks gerak Zeno bertemu Achilles di lintasan debu Olympia — apakah langkah tercepat dapat mengejar jarak tak terhingga?",
            worldLocationsCsv = "Lintasan Olympia,Kuil Marmer,Gerbang Waktu",
            styleBibleSummary = "Classical Mediterranean twilight, olive bronze, marble dust, Indonesian philosophical narration."
        )
    )

    fun characters(): List<CharacterEntity> = listOf(
        CharacterEntity(
            id = "char_kael",
            projectId = PROJ_REGRESI,
            name = "Kael",
            role = "Protagonist / Swordsman Regressor",
            voiceId = "id-ID-ArdiNeural",
            consistencyPromptBlock = "Young adult male swordsman, obsidian cloak with frayed gold trim, scar across left brow, silver-black windswept hair, twin iron hilt.",
            paletteHex = "#C7A46A",
            referencePlaceholderLabel = "KAEL_REF_V0 (Placeholder)",
            consistencyStatus = "UNPROVEN"
        ),
        CharacterEntity(
            id = "char_vorn",
            projectId = PROJ_REGRESI,
            name = "Vorn",
            role = "Antagonist / Iron Gate Commander",
            voiceId = "id-ID-ArdiNeural",
            consistencyPromptBlock = "Tall armored commander, scarred steel pauldrons, crimson inner cape, heavy iron greatsword, stern angular jaw.",
            paletteHex = "#9E4743",
            referencePlaceholderLabel = "VORN_REF_V0 (Placeholder)",
            consistencyStatus = "UNPROVEN"
        ),
        CharacterEntity(
            id = "char_lyra",
            projectId = PROJ_REGRESI,
            name = "Lyra",
            role = "Arcane Witness / Chrono Weaver",
            voiceId = "id-ID-GadisNeural",
            consistencyPromptBlock = "Slender mage in charcoal mantle, pale amber eyes, glowing bronze astrolabe suspended near wrist, braided ash hair.",
            paletteHex = "#6D8F9E",
            referencePlaceholderLabel = "LYRA_REF_V0 (Placeholder)",
            consistencyStatus = "UNPROVEN"
        ),
        CharacterEntity(
            id = "char_achilles",
            projectId = PROJ_ZENO,
            name = "Achilles",
            role = "Hero / Swift Runner",
            voiceId = "id-ID-ArdiNeural",
            consistencyPromptBlock = "Greek hoplite runner, bronze greaves, crimson chlamys cloak, dusty sandals — WARNING: frame drift observed in ep 1.",
            paletteHex = "#C7A46A",
            referencePlaceholderLabel = "ACHILLES_REF_V0 (Placeholder)",
            consistencyStatus = "UNPROVEN"
        ),
        CharacterEntity(
            id = "char_zeno",
            projectId = PROJ_ZENO,
            name = "Zeno",
            role = "Philosopher / Paradox Architect",
            voiceId = "id-ID-ArdiNeural",
            consistencyPromptBlock = "Bearded Eleatic philosopher in draped bone-linen himation, holding brass dividers and stone tablet.",
            paletteHex = "#8E877B",
            referencePlaceholderLabel = "ZENO_REF_V0 (Placeholder)",
            consistencyStatus = "UNPROVEN"
        )
    )

    fun episodes(): List<EpisodeEntity> = listOf(
        EpisodeEntity(
            id = EP_REGRESI_1,
            projectId = PROJ_REGRESI,
            title = "Ep 1 — Sumpah di Gerbang Besi",
            pipelineMode = PipelineMode.V1_MANHWA,
            currentStepIndex = 5, // Ready at Step 6: Human Approval Gate (0-indexed 5)
            status = EpisodeStatus.AWAITING_APPROVAL,
            aspectRatio = "9:16",
            sceneCount = 12,
            budgetSpentUsd = 0.0,
            knownFlawNote = "Character consistency UNPROVEN: Kael, Vorn, and Lyra use placeholder references only.",
            lastExportFormatNote = "PNG (800x1600/panel) + PDF + manifest.json"
        ),
        EpisodeEntity(
            id = EP_ZENO_1,
            projectId = PROJ_ZENO,
            title = "Ep 1 — Paradoks Langkah Tak Terhingga",
            pipelineMode = PipelineMode.V2_VIDEO,
            currentStepIndex = 7, // Ready at Step 8: Human Gate (0-indexed 7 of 9 steps)
            status = EpisodeStatus.AWAITING_APPROVAL,
            aspectRatio = "16:9",
            sceneCount = 3,
            budgetSpentUsd = 0.0,
            knownFlawNote = "Known flaw: Hero's face and clothes change between frames (consistency unproven). 16:9 master only — no 9:16 cut made yet.",
            lastExportFormatNote = "Ken Burns fallback preview + .srt + manifest.json"
        )
    )

    fun regresiPanels(): List<ShotPanelEntity> {
        val configs = listOf(
            Triple("Menara Abu", "Kael jatuh berlutut di puncak Menara Abu yang runtuh, pedang patah di tangannya.", LightingMode.DARK),
            Triple("Menara Abu", "Cahaya jam pasir retak membelah langit hitam saat regresi dimulai.", LightingMode.LIGHT),
            Triple("Gerbang Besi", "Kael terbangun sepuluh tahun lebih awal di depan Gerbang Besi yang masih utuh.", LightingMode.DARK),
            Triple("Gerbang Besi", "Close-up mata Kael memantulkan bara api obor penjaga gerbang.", LightingMode.LIGHT),
            Triple("Aula Pedang", "Vorn melangkah keluar dari bayangan Aula Pedang dengan pedang besarnya.", LightingMode.DARK),
            Triple("Aula Pedang", "Tatapan tajam antara Kael dan Vorn sebelum duel latihan dimulai.", LightingMode.DARK),
            Triple("Aula Pedang", "Bilah pedang Kael menangkis tebasan berat Vorn dengan percikan emas.", LightingMode.LIGHT),
            Triple("Altar Retak", "Lyra muncul di dekat Altar Retak membawa astrolab perunggu yang berputar.", LightingMode.DARK),
            Triple("Altar Retak", "Simbol waktu kuno menyala redup di telapak tangan Kael.", LightingMode.LIGHT),
            Triple("Altar Retak", "Lyra memperingatkan Kael tentang harga dari setiap garis waktu yang diubah.", LightingMode.DARK),
            Triple("Gerbang Besi", "Lonceng malam Gerbang Besi berdentang menandai awal pengepungan pertama.", LightingMode.DARK),
            Triple("Gerbang Besi", "Siluet Kael berdiri tegak menghadapi badai abu dengan pedang terhunus.", LightingMode.LIGHT)
        )
        val accents = listOf(
            "#C7A46A", "#E2BA78", "#9E7E4F", "#D49B4B",
            "#9E4743", "#B55D58", "#E3A857", "#6D8F9E",
            "#C7A46A", "#7A9CAE", "#B06A4A", "#C7A46A"
        )
        val palettes = listOf(
            "#141318 / #2A211C", "#1E1B16 / #C7A46A", "#101216 / #3D352B", "#1A1410 / #D49B4B",
            "#191113 / #9E4743", "#141418 / #493836", "#231A12 / #E3A857", "#11171C / #6D8F9E",
            "#161412 / #C7A46A", "#12181E / #7A9CAE", "#1B1310 / #B06A4A", "#141210 / #C7A46A"
        )
        val modes = listOf(
            "SOLO_KAEL", "ENV_TIME_RIFT", "WIDE_KAEL", "CLOSEUP_KAEL",
            "SOLO_VORN", "DUO_KAEL_VORN", "ACTION_CLASH", "SOLO_LYRA",
            "DETAIL_SIGIL", "DUO_KAEL_LYRA", "ENV_SIEGE", "HERO_POSE_KAEL"
        )
        return configs.mapIndexed { idx, (loc, action, light) ->
            val num = idx + 1
            val shotId = "reg_p_${num.toString().padStart(2, '0')}"
            ShotPanelEntity(
                id = shotId,
                episodeId = EP_REGRESI_1,
                orderIndex = num,
                sceneNumber = ((idx / 4) + 1),
                sceneTag = loc,
                actionDescription = action,
                lightingMode = light,
                accentHex = accents[idx],
                characterMode = modes[idx],
                paletteOverrideHex = palettes[idx],
                cameraMotion = if (idx % 2 == 0) CameraMotion.ZOOM_OUT else CameraMotion.ZOOM_IN,
                requestedMotion = CameraMotion.ZOOM_IN,
                transition = TransitionType.CUT,
                durationSec = 3.5,
                qcVerdict = QcVerdict.MOCK_PASSED,
                renderAttempts = 1,
                generatedPrompt = "B2_V1 [MOCK] | scene:$loc | mode:${modes[idx]} | light:${light.label} | accent:${accents[idx]} | palette:${palettes[idx]} | action:$action",
                activeAssetId = "ver_${shotId}_1"
            )
        }
    }

    fun regresiLines(): List<ScriptLineEntity> = listOf(
        ScriptLineEntity("rl_01", "reg_p_01", 1, LineKind.NARRATION, "Narrator", "somber", "Di puncak Menara Abu, nyawaku berakhir di ujung pedang sekutuku sendiri.", 0.50f, 0.14f),
        ScriptLineEntity("rl_02", "reg_p_02", 1, LineKind.SFX, "SFX", "sharp", "KRAK—! DETAK WAKTU BERBALIK!", 0.50f, 0.48f),
        ScriptLineEntity("rl_03", "reg_p_03", 1, LineKind.DIALOGUE, "Kael", "shocked", "Gerbang Besi masih berdiri... Ini sepuluh tahun sebelum kehancuran.", 0.42f, 0.22f),
        ScriptLineEntity("rl_04", "reg_p_04", 1, LineKind.NARRATION, "Narrator", "tense", "Kali ini, aku tidak akan membiarkan satu pun pengkhianat lolos.", 0.50f, 0.82f),
        ScriptLineEntity("rl_05", "reg_p_05", 1, LineKind.DIALOGUE, "Vorn", "commanding", "Kael! Pedangmu gemetar sebelum kita bahkan bertukar satu tebasan.", 0.38f, 0.20f),
        ScriptLineEntity("rl_06", "reg_p_06", 1, LineKind.DIALOGUE, "Kael", "cold", "Jangan samakan aku dengan bayangan kemarin, Komandan Vorn.", 0.62f, 0.72f),
        ScriptLineEntity("rl_07", "reg_p_07", 1, LineKind.SFX, "SFX", "intense", "TRANG!!", 0.68f, 0.34f),
        ScriptLineEntity("rl_08", "reg_p_07", 2, LineKind.DIALOGUE, "Vorn", "surprised", "Kecepatan itu... sejak kapan kau membaca gerakanku?", 0.35f, 0.78f),
        ScriptLineEntity("rl_09", "reg_p_08", 1, LineKind.DIALOGUE, "Lyra", "mysterious", "Bukan sekadar kecepatan, Kael. Astrolabku mencatat aroma waktu yang terbakar.", 0.45f, 0.20f),
        ScriptLineEntity("rl_10", "reg_p_09", 1, LineKind.NARRATION, "Narrator", "quiet", "Tanda di telapak tanganku berdenyut—sebuah utang pada masa depan.", 0.50f, 0.84f),
        ScriptLineEntity("rl_11", "reg_p_10", 1, LineKind.DIALOGUE, "Lyra", "urgent", "Jika kau mengubah nasib gerbang ini, siapa yang akan membayar harganya?", 0.48f, 0.22f),
        ScriptLineEntity("rl_12", "reg_p_11", 1, LineKind.SFX, "SFX", "deep", "DONG... DONG...", 0.50f, 0.25f),
        ScriptLineEntity("rl_13", "reg_p_12", 1, LineKind.DIALOGUE, "Kael", "resolute", "Biar aku sendiri yang menanggungnya. Babak kedua dimulai malam ini.", 0.50f, 0.78f)
    )

    fun zenoShots(): List<ShotPanelEntity> {
        val data = listOf(
            Triple("Lintasan Olympia", "Wide establishing lintasan debu Olympia di bawah senja tembaga; Achilles bersiap di garis awal.", CameraMotion.ZOOM_OUT),
            Triple("Lintasan Olympia", "Close-up sandal perunggu Achilles menjejak tanah saat kura-kura bergerak di kejauhan.", CameraMotion.ZOOM_IN),
            Triple("Kuil Marmer", "Zeno berdiri di tangga Kuil Marmer menggambar garis bagi tak terhingga dengan jangka kuningan.", CameraMotion.PAN_RIGHT),
            Triple("Kuil Marmer", "Visualisasi jarak yang terus terbelah dua — setengah, seperempat, seperdelapan tanpa habis.", CameraMotion.ZOOM_IN),
            Triple("Gerbang Waktu", "Achilles berlari menembus debu cahaya namun bayangannya tampak tertinggal di belakang.", CameraMotion.ZOOM_OUT),
            Triple("Gerbang Waktu", "Close-up wajah Achilles berubah di frame akhir — paradoks berhenti di ambang Gerbang Waktu.", CameraMotion.ZOOM_IN)
        )
        val scenes = listOf(1, 1, 2, 2, 3, 3)
        val transitions = listOf(
            TransitionType.FADE_BLACK, TransitionType.CUT, TransitionType.CROSSFADE,
            TransitionType.CUT, TransitionType.CROSSFADE, TransitionType.FADE_BLACK
        )
        val durations = listOf(4.5, 4.0, 5.0, 4.5, 4.0, 5.0)
        val modes = listOf("WIDE_ACHILLES", "DETAIL_SANDAL", "SOLO_ZENO", "CONCEPT_PARADOX", "RUN_ACHILLES", "CLOSEUP_DRIFT")
        return data.mapIndexed { idx, (loc, action, cam) ->
            val num = idx + 1
            val shotId = "zeno_s_${num.toString().padStart(2, '0')}"
            ShotPanelEntity(
                id = shotId,
                episodeId = EP_ZENO_1,
                orderIndex = num,
                sceneNumber = scenes[idx],
                sceneTag = loc,
                actionDescription = action,
                lightingMode = if (idx % 2 == 0) LightingMode.DARK else LightingMode.LIGHT,
                accentHex = "#C7A46A",
                characterMode = modes[idx],
                paletteOverrideHex = if (scenes[idx] == 2) "#181715 / #8E877B" else "#12100E / #C7A46A",
                cameraMotion = cam,
                requestedMotion = cam,
                transition = transitions[idx],
                durationSec = durations[idx],
                qcVerdict = QcVerdict.MOCK_PASSED,
                renderAttempts = 1,
                generatedPrompt = "B2_V2 [MOCK] | scene:${scenes[idx]} ($loc) | cam:${cam.label} | trans:${transitions[idx].label} | action:$action",
                activeAssetId = "ver_${shotId}_1"
            )
        }
    }

    fun zenoLines(): List<ScriptLineEntity> = listOf(
        ScriptLineEntity("zl_01", "zeno_s_01", 1, LineKind.NARRATION, "Zeno", "philosophical", "Bayangkan Achilles, pelari tercepat di seluruh Yunani, menantang seekor kura-kura yang diberi jarak awal.", 0.50f, 0.85f),
        ScriptLineEntity("zl_02", "zeno_s_02", 1, LineKind.DIALOGUE, "Achilles", "confident", "Satu tarikan napas saja, jarak itu akan lenyap di bawah langkahku.", 0.50f, 0.85f),
        ScriptLineEntity("zl_03", "zeno_s_03", 1, LineKind.DIALOGUE, "Zeno", "calm", "Untuk mengejarnya, kau harus tiba di titik tempat ia bermula. Saat kau tiba, ia telah bergeser sedikit ke depan.", 0.50f, 0.85f),
        ScriptLineEntity("zl_04", "zeno_s_04", 1, LineKind.NARRATION, "Zeno", "analytical", "Setengah jarak, seperempat, seperdelapan. Setiap ruang selalu dapat dibagi lagi menjadi tak terhingga.", 0.50f, 0.85f),
        ScriptLineEntity("zl_05", "zeno_s_05", 1, LineKind.SFX, "SFX", "echo", "HEMBUSAN ANGIN OLYMPIA...", 0.50f, 0.85f),
        ScriptLineEntity("zl_06", "zeno_s_06", 1, LineKind.NARRATION, "Zeno", "reflective", "Secara logika, gerak adalah ilusi. Namun di dunia nyata, sang pahlawan tetap melampaui garis akhir.", 0.50f, 0.85f)
    )

    fun initialAssetVersions(
        regresiShots: List<ShotPanelEntity>,
        zenoShots: List<ShotPanelEntity>
    ): List<AssetVersionEntity> {
        val now = 1764180000000L
        return (regresiShots + zenoShots).map { shot ->
            AssetVersionEntity(
                id = "ver_${shot.id}_1",
                shotId = shot.id,
                versionNumber = 1,
                providerUsed = if (shot.episodeId == EP_ZENO_1) "MOCK + MOCK_TTS (id-ID-ArdiNeural)" else "MOCK",
                isMock = true,
                promptSnapshot = shot.generatedPrompt,
                paletteHex = shot.paletteOverrideHex,
                estimatedCostUsd = 0.0,
                audioDurationSec = shot.durationSec,
                qcNotes = "Mock procedural placeholder passed structural check ($0.00).",
                createdAtMillis = now
            )
        }
    }
}
