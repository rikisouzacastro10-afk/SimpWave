package com.simpwave.app.model

import androidx.compose.ui.graphics.Color

enum class UiCategory(val label: String) {
    MODERNO("Moderno"),
    RETRO("Retrô 60 FPS"),
    IPOD("Estilo iPod")
}

/**
 * Full 23-UI catalog organized into 3 categories:
 * - 3 Redesigned Modern UIs
 * - 10 Authorial Retro 60 FPS Hardware UIs
 * - 10 Authorial iPod Click Wheel / Apple Classic UIs
 * Every single UI has its own dedicated layout, mechanics, and 60 FPS animations.
 */
enum class AppUiTheme(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val category: UiCategory,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBackground: Color,
    val isImplemented: Boolean = true
) {
    // --- 3 Redesigned Modern UIs ---
    SIMPMUSIC_DARK_AMOLED(
        id = "simpmusic_dark_amoled",
        displayName = "SimpMusic Liquid AMOLED",
        subtitle = "Imersivo #000000 com ondas líquidas animadas e glassmorphism em camadas",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF8B5CF6),
        previewSecondary = Color(0xFF00E5FF),
        previewBackground = Color(0xFF000000)
    ),
    SPOTIFY_ADAPTIVE_STUDIO(
        id = "spotify_adaptive_studio",
        displayName = "Editorial Spectrum Studio",
        subtitle = "Estilo revista assimétrico com espectro gigante e letra integrada",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF1DB954),
        previewSecondary = Color(0xFF4ADE80),
        previewBackground = Color(0xFF121212)
    ),
    MINIMALIST_ZEN(
        id = "minimalist_zen",
        displayName = "Zen Stacked Parallax",
        subtitle = "Cartões empilhados flutuantes com parallax 3D e gestos na capa",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFE2E8F0),
        previewSecondary = Color(0xFF94A3B8),
        previewBackground = Color(0xFF090B10)
    ),

    // --- 10 Authorial Retro 60 FPS UIs ---
    WINAMP_CLASSIC(
        id = "winamp_classic",
        displayName = "Winamp 2.9 Classic",
        subtitle = "Janela dupla skeuomórfica, marquee LED verde e espectro de 16 barras",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF22C55E),
        previewSecondary = Color(0xFFEAB308),
        previewBackground = Color(0xFF1E2229)
    ),
    WALKMAN_CASSETTE(
        id = "walkman_cassette",
        displayName = "Sony Walkman Cassete",
        subtitle = "Tampa acrílica transparente, carretéis dentados girando e teclas 3D",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF97316),
        previewSecondary = Color(0xFF94A3B8),
        previewBackground = Color(0xFF141821)
    ),
    VINYL_TURNTABLE(
        id = "vinyl_turntable",
        displayName = "Turntable Hi-Fi 33 RPM",
        subtitle = "Disco de vinil giratório, rótulo com capa e braço fonocaptor articulado",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFD97706),
        previewSecondary = Color(0xFFFDE68A),
        previewBackground = Color(0xFF1A1410)
    ),
    BOOMBOX_80S(
        id = "boombox_80s",
        displayName = "Boombox Ghettoblaster",
        subtitle = "Woofers pulsantes a 60 FPS e medidores VU analógicos L/R",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFEF4444),
        previewSecondary = Color(0xFFE5E7EB),
        previewBackground = Color(0xFF17171B)
    ),
    VALVE_RADIO_VFD(
        id = "valve_radio_vfd",
        displayName = "Rádio Valvulado & VFD",
        subtitle = "Válvulas incandescentes pulsando e visor VFD ciano segmentado",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFFB923C),
        previewSecondary = Color(0xFF2DD4BF),
        previewBackground = Color(0xFF1E130B)
    ),
    VAPORWAVE_CRT(
        id = "vaporwave_crt",
        displayName = "TV CRT Synthwave 84",
        subtitle = "Monitor CRT com scanlines, sol listrado e grade 3D infinita",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFEC4899),
        previewSecondary = Color(0xFF22D3EE),
        previewBackground = Color(0xFF180826)
    ),
    REEL_TO_REEL(
        id = "reel_to_reel",
        displayName = "Akai Rolo Magnético",
        subtitle = "Carretéis metálicos de 10.5\" em sincronia com VU meters âmbar",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF59E0B),
        previewSecondary = Color(0xFFCBD5E1),
        previewBackground = Color(0xFF1A1C20)
    ),
    JUKEBOX_NEON(
        id = "jukebox_neon",
        displayName = "Jukebox Wurlitzer Neon",
        subtitle = "Arco de tubos neon multicor 60 FPS e seletor alfanumérico da fila",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF43F5E),
        previewSecondary = Color(0xFF38BDF8),
        previewBackground = Color(0xFF1C0915)
    ),
    MINIDISC_CYBER(
        id = "minidisc_cyber",
        displayName = "Sony MiniDisc MZ-R90",
        subtitle = "Disco óptico iridescente girando em cartucho translúcido",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF3B82F6),
        previewSecondary = Color(0xFFFB923C),
        previewBackground = Color(0xFF0A1428)
    ),
    CRT_OSCILLOSCOPE(
        id = "crt_oscilloscope",
        displayName = "Osciloscópio Fósforo P31",
        subtitle = "Forma de onda senoidal/Lissajous em tempo real com knobs giratórios",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF4ADE80),
        previewSecondary = Color(0xFF22C55E),
        previewBackground = Color(0xFF051409)
    ),

    // --- 10 Authorial iPod Click Wheel UIs ---
    IPOD_CLASSIC_SILVER(
        id = "ipod_classic_silver",
        displayName = "iPod Classic Cover Flow",
        subtitle = "Alumínio escovado, Cover Flow 3D e Click Wheel angular (atan2) háptica",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFD4D7DD),
        previewSecondary = Color(0xFF3B82F6),
        previewBackground = Color(0xFF26282E)
    ),
    IPOD_CLASSIC_U2(
        id = "ipod_classic_u2",
        displayName = "iPod Classic U2 Crimson",
        subtitle = "Preto fosco, Click Wheel vermelha pulsante e menu deslizante",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFDC2626),
        previewSecondary = Color(0xFFFCA5A5),
        previewBackground = Color(0xFF09090B)
    ),
    IPOD_NANO_CHROMA(
        id = "ipod_nano_chroma",
        displayName = "iPod Nano 4G Chroma",
        subtitle = "Chassi alongado âmbar metálico com barra croma e Click Wheel",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFF59E0B),
        previewSecondary = Color(0xFFFDE047),
        previewBackground = Color(0xFF221604)
    ),
    IPOD_MINI_AQUA(
        id = "ipod_mini_aqua",
        displayName = "iPod Mini LCD Retro",
        subtitle = "Display LCD azul-petróleo retroiluminado em blocos pixel-art",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF22D3EE),
        previewSecondary = Color(0xFFA5F3FC),
        previewBackground = Color(0xFF0B2228)
    ),
    IPOD_NANO_WATCH(
        id = "ipod_nano_watch",
        displayName = "iPod Nano 6G Watch",
        subtitle = "Formato quadrado compacto com mostrador analógico e controles táteis",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF818CF8),
        previewSecondary = Color(0xFFC7D2FE),
        previewBackground = Color(0xFF14162B)
    ),
    IPOD_SHUFFLE_CLIP(
        id = "ipod_shuffle_clip",
        displayName = "iPod Shuffle LED Clip",
        subtitle = "Corpo clip minimalista, anel LED pulsante e pad circular 3D",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF34D399),
        previewSecondary = Color(0xFFE5E7EB),
        previewBackground = Color(0xFF181B20)
    ),
    IPOD_TOUCH_1G(
        id = "ipod_touch_1g",
        displayName = "iPod Touch Glass 2007",
        subtitle = "Vidro com reflexo diagonal, dock espelhado e deslize para pular",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF60A5FA),
        previewSecondary = Color(0xFFE0F2FE),
        previewBackground = Color(0xFF0A0D14)
    ),
    IPOD_HIFI_DOCK(
        id = "ipod_hifi_dock",
        displayName = "iPod Hi-Fi Speaker Dock",
        subtitle = "iPod acoplado na caixa acústica com ondas sonoras animadas",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFF8FAFC),
        previewSecondary = Color(0xFF38BDF8),
        previewBackground = Color(0xFF1A1E26)
    ),
    IPOD_TRANSPARENT_MOD(
        id = "ipod_transparent_mod",
        displayName = "iPod Clear PCB Mod",
        subtitle = "Carcaça transparente exibindo circuitos, bateria e LEDs pulsando",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF22D3EE),
        previewSecondary = Color(0xFFA855F7),
        previewBackground = Color(0xFF0B1117)
    ),
    IPOD_GOLD_EDITION(
        id = "ipod_gold_edition",
        displayName = "iPod 24K Gold Edition",
        subtitle = "Reflexo metálico dourado animado a 60 FPS com Click Wheel gravada",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFFBBF24),
        previewSecondary = Color(0xFFFEF08A),
        previewBackground = Color(0xFF1E1706)
    )
}

/**
 * Dynamic colors extracted from the current track's artwork via AndroidX Palette.
 */
data class ArtworkPalette(
    val dominant: Color = Color(0xFF7C4DFF),
    val vibrant: Color = Color(0xFF00E5FF),
    val darkVibrant: Color = Color(0xFF1A1033),
    val muted: Color = Color(0xFF28223D),
    val onAccent: Color = Color.White
)
