package com.example.spelltracker.data

data class ThemeColors(
    val top: Int, val bottom: Int, val card: Int, val accent: Int, val highlight: Int,
) {
    fun values() = listOf(top, bottom, card, accent, highlight)

    companion object {
        val amethyst = ThemeColors(0x241935, 0x130F20, 0x251E37, 0xFFD16F, 0xCCAAFF)
        val classPresets = mapOf(
            //                     Gradient start/end, card, accent, highlight
            "bard" to ThemeColors(0x481630, 0x1D0D21, 0x37162F, 0xFFA8D8, 0xFFDC91),
            "wizard" to ThemeColors(0x142E63, 0x080E29, 0x192951, 0x8BCCFF, 0xE0DBFF),
            "druid" to ThemeColors(0x213B18, 0x0D190F, 0x1E321E, 0xB0E878, 0xFFD59A),
            "cleric" to ThemeColors(0x273747, 0x111B28, 0x233142, 0xFFF4CF, 0xA6E5FF),
            "warlock" to ThemeColors(0x3B165B, 0x130A22, 0x301642, 0xD6ACFF, 0x8AFBD3),
            "paladin" to ThemeColors(0x292A52, 0x101225, 0x22233D, 0xFFDA64, 0xFFF4DB),
            "ranger" to ThemeColors(0x093D36, 0x091818, 0x13332D, 0x71E8BC, 0xD9DCA6),
            "sorcerer" to ThemeColors(0x55131C, 0x200911, 0x40131C, 0xFFA78E, 0xFFCE78),
            "artificer" to ThemeColors(0x472A15, 0x191311, 0x362317, 0xFFB66E, 0x74E5FF),
            "mystic" to ThemeColors(0x2D303A, 0x0D0E15, 0x252731, 0xD0D9F2, 0xBAB7FF),
        )
        val presets = mapOf(
            "amethyst" to amethyst,
            "forest" to ThemeColors(0x10382F, 0x091B17, 0x16332A, 0xFFC474, 0x82EDBC),
            "midnight" to ThemeColors(0x182D50, 0x080E20, 0x162440, 0x69E6EE, 0xC4BAFF),
        ) + classPresets

        fun parse(fields: List<String>): ThemeColors? {
            if (fields.size != 5 || fields.any { !it.matches(Regex("[a-fA-F0-9]{6}")) }) return null
            val (top, bottom, card, accent, highlight) = fields.map { it.toInt(16) }
            return ThemeColors(top, bottom, card, accent, highlight)
        }
    }
}

fun Int.hexRgb() = toString(16).padStart(6, '0').uppercase()

data class SavedTheme(val name: String, val colors: ThemeColors)

data class ThemeLibrary(
    val global: String = "amethyst",
    val personal: Map<Long, String> = emptyMap(),
    val custom: Map<String, SavedTheme> = emptyMap(),
) {
    fun colors(id: String) = ThemeColors.presets[id] ?: custom[id]?.colors
    fun active(hero: Long?) = colors(personal[hero] ?: global) ?: colors(global) ?: ThemeColors.amethyst

    fun remove(id: String): ThemeLibrary {
        if (id !in custom) return this
        return copy(
            global = if (global == id) "amethyst" else global,
            personal = personal.filterValues { it != id },
            custom = custom - id,
        )
    }

    // Each entry can be recovered independently. The final field may contain delimiters.
    fun encode() = buildMap {
        put("global", global)
        personal.forEach { (hero, id) -> put("hero.$hero", id) }
        custom.forEach { (id, theme) ->
            val rgb = theme.colors.values().joinToString(",") { it.hexRgb() }
            put("style.$id", "$rgb,${theme.name}")
        }
    }

    companion object {
        fun decode(entries: Map<String, *>): ThemeLibrary {
            val custom = mutableMapOf<String, SavedTheme>()
            for ((key, value) in entries) {
                if (!key.startsWith("style.") || value !is String) continue
                val id = key.removePrefix("style.")
                if (id.isBlank() || id in ThemeColors.presets) continue
                val fields = value.split(',', limit = 6)
                if (fields.size != 6 || fields.last().isBlank()) continue
                val colors = ThemeColors.parse(fields.take(5)) ?: continue
                custom[id] = SavedTheme(fields.last(), colors)
            }
            val valid = ThemeColors.presets.keys + custom.keys
            val personal = buildMap {
                for ((key, id) in entries) {
                    if (!key.startsWith("hero.") || id !is String || id !in valid) continue
                    put(key.removePrefix("hero.").toLongOrNull() ?: continue, id)
                }
            }
            return ThemeLibrary((entries["global"] as? String)?.takeIf { it in valid } ?: "amethyst",
                personal, custom)
        }
    }
}
