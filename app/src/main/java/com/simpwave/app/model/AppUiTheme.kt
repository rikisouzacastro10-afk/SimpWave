package com.simpwave.app.model

import androidx.compose.ui.graphics.Color

enum class UiCategory(val label: String) {
    MODERNO("Moderno"),
    RETRO("Retrô 60 FPS"),
    IPOD("iPod Click Wheel")
}

/**
 * Registro único das 45 interfaces portadas do sonicsynth-ref:
 * - 8 iPods (Click Wheel / LCD / menus)
 * - 20 aparelhos retrô (hardware, VU, CRT, neon)
 * - 17 layouts modernos (editorial, glass, bento, HUD...)
 *
 * Nenhum id é duplicado e a ordem dos dispatchers segue exatamente esta lista.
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
    // ======================= 8 iPOD CLICK WHEEL =======================
    IPOD_CLASSIC(
        id = "ipod-classic",
        displayName = "iPod Classic 6G",
        subtitle = "Alumínio escovado, Cover Flow 3D, LCD branco e Click Wheel atan2 háptica",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFD4D7DD),
        previewSecondary = Color(0xFF3B82F6),
        previewBackground = Color(0xFF1B1D22)
    ),
    IPOD_NANO_CHROMA(
        id = "ipod-nano-chroma",
        displayName = "iPod Nano 4G Chroma",
        subtitle = "Chassi alongado âmbar metálico, barra croma e roda prateada",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFF59E0B),
        previewSecondary = Color(0xFFFDE047),
        previewBackground = Color(0xFF221604)
    ),
    IPOD_MINI_EINK(
        id = "ipod-mini-eink",
        displayName = "iPod Mini E-Ink",
        subtitle = "Tela eletroforética em blocos, contraste papel e roda grafite",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF9CA3AF),
        previewSecondary = Color(0xFFE5E7EB),
        previewBackground = Color(0xFF26282A)
    ),
    IPOD_ATOMIC_CLEAR(
        id = "ipod-transparent-atomic",
        displayName = "iPod Atomic Clear",
        subtitle = "Carcaça translúcida com PCB, bateria, bobina de cobre e LEDs",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFF22D3EE),
        previewSecondary = Color(0xFFA855F7),
        previewBackground = Color(0xFF0B1117)
    ),
    IPOD_CYBER_STEALTH(
        id = "ipod-cyber-u2-stealth",
        displayName = "iPod Cyber U2 Stealth",
        subtitle = "Preto fosco, vermelho U2 pulsante e display âmbar furtivo",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFDC2626),
        previewSecondary = Color(0xFFFCA5A5),
        previewBackground = Color(0xFF09090B)
    ),
    IPOD_GOLD_ATELIER(
        id = "ipod-gold-atelier",
        displayName = "iPod Gold Atelier",
        subtitle = "Ourivesaria 24K com brilho diagonal e roda gravada à mão",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFFBBF24),
        previewSecondary = Color(0xFFFEF08A),
        previewBackground = Color(0xFF1E1706)
    ),
    IPOD_KAWAII_STRAWBERRY(
        id = "ipod-kawaii-strawberry",
        displayName = "iPod Kawaii Strawberry",
        subtitle = "Laço de fita, morangos flutuantes, tela rosa e roda cremosa",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFFB7185),
        previewSecondary = Color(0xFFFDE68A),
        previewBackground = Color(0xFF2A0E18)
    ),
    IPOD_KAWAII_CLOUD(
        id = "ipod-kawaii-cloud-dream",
        displayName = "iPod Kawaii Cloud Dream",
        subtitle = "Nuvens em deriva, estrelas cintilantes e roda lilás macia",
        category = UiCategory.IPOD,
        previewPrimary = Color(0xFFA5B4FC),
        previewSecondary = Color(0xFFF0ABFC),
        previewBackground = Color(0xFF14162B)
    ),

    // ======================= 20 RETRO HARDWARE =======================
    WALKMAN_CASSETTE(
        id = "retro-walkman-cassette",
        displayName = "Sony Walkman Cassete",
        subtitle = "Tampa acrílica, carretéis dentados girando e teclas 3D prateadas",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF97316),
        previewSecondary = Color(0xFFCBD5E1),
        previewBackground = Color(0xFF141821)
    ),
    WINAMP_RACK(
        id = "retro-winamp-rack",
        displayName = "Winamp Rack 60 FPS",
        subtitle = "Rack de servidor com 32 barras segmentadas e marquee neon",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF22C55E),
        previewSecondary = Color(0xFF0EA5E9),
        previewBackground = Color(0xFF0A0F0C)
    ),
    VINYL_TURNTABLE(
        id = "retro-vinyl-turntable",
        displayName = "Turntable Hi-Fi 33 RPM",
        subtitle = "Vinil giratório, rótulo com capa e braço fonocaptor articulado",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFD97706),
        previewSecondary = Color(0xFFFDE68A),
        previewBackground = Color(0xFF1A1410)
    ),
    VFD_CRT(
        id = "retro-vfd-crt",
        displayName = "Rádio VFD Valvulado",
        subtitle = "Válvulas incandescentes, VU meters e visor VFD ciano",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF2DD4BF),
        previewSecondary = Color(0xFFFB923C),
        previewBackground = Color(0xFF1E130B)
    ),
    BOOMBOX(
        id = "retro-boombox-ghettoblaster",
        displayName = "Boombox Ghettoblaster",
        subtitle = "Woofers pulsantes, fitas duplas e VU analógicos L/R",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFEF4444),
        previewSecondary = Color(0xFFE5E7EB),
        previewBackground = Color(0xFF17171B)
    ),
    MINIDISC_Y2K(
        id = "retro-minidisc-y2k",
        displayName = "MiniDisc Y2K",
        subtitle = "Cartucho cromado azul, disco iridescente e display azul Y2K",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF3B82F6),
        previewSecondary = Color(0xFF93C5FD),
        previewBackground = Color(0xFF0A1428)
    ),
    JUKEBOX_NEON(
        id = "retro-arcade-jukebox",
        displayName = "Jukebox Wurlitzer Neon",
        subtitle = "Arco de neon multicor, seletor A1-Z9 e bolhas de vinil",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF43F5E),
        previewSecondary = Color(0xFF38BDF8),
        previewBackground = Color(0xFF1C0915)
    ),
    REEL_TO_REEL(
        id = "retro-reel-to-reel",
        displayName = "Akai Rolo Magnético",
        subtitle = "Carretéis 10.5\" sincronizados, fita deslizante e VU âmbar",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF59E0B),
        previewSecondary = Color(0xFFCBD5E1),
        previewBackground = Color(0xFF1A1C20)
    ),
    KAWAII_TAMAGOTCHI(
        id = "retro-kawaii-tamagotchi",
        displayName = "Kawaii Tamagotchi",
        subtitle = "Ovo pastel, bichinho pixelado pulando e coração de vida",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF9A8D4),
        previewSecondary = Color(0xFF6EE7B7),
        previewBackground = Color(0xFF2A1220)
    ),
    KAWAII_RADIO(
        id = "retro-kawaii-bento-radio",
        displayName = "Kawaii Bento Radio",
        subtitle = "Rádio bentô pastel com antena, notas flutuantes e knobs fofos",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFFDBA74),
        previewSecondary = Color(0xFF86EFAC),
        previewBackground = Color(0xFF241711)
    ),
    TPS_L2(
        id = "retro-tps-l2-1979",
        displayName = "TPS-L2 1979",
        subtitle = "O primeiro Walkman: azul metálico, laranja e fone prateado",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF2563EB),
        previewSecondary = Color(0xFFF97316),
        previewBackground = Color(0xFF121A2A)
    ),
    WINAMP_CLASSIC(
        id = "retro-winamp-classic-291",
        displayName = "Winamp 2.91 Classic",
        subtitle = "Janela dupla skeuomórfica, marquee LED verde e 16 barras",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF22C55E),
        previewSecondary = Color(0xFFEAB308),
        previewBackground = Color(0xFF1E2229)
    ),
    MINIDISC_MZ_R50(
        id = "retro-minidisc-mz-r50",
        displayName = "Sony MZ-R50",
        subtitle = "MiniDisc prateado de 1997 com LCD remoto e disco óptico",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF60A5FA),
        previewSecondary = Color(0xFFE2E8F0),
        previewBackground = Color(0xFF111827)
    ),
    TV_CRT_VHS(
        id = "retro-tv-crt-trinitron-vhs",
        displayName = "TV CRT Trinitron VHS",
        subtitle = "Monitor de tubo com scanlines, VHS tracking e sol synthwave",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFEC4899),
        previewSecondary = Color(0xFF22D3EE),
        previewBackground = Color(0xFF180826)
    ),
    DUALSCREEN_3DS(
        id = "retro-dualscreen-3ds-sp",
        displayName = "Dual Screen 3DS SP",
        subtitle = "Duas telas clamshell, caneta stylus e menu de cartucho",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF3B82F6),
        previewSecondary = Color(0xFF34D399),
        previewBackground = Color(0xFF0F172A)
    ),
    SYNTH_OP1(
        id = "retro-synth-op1-studio",
        displayName = "Synth OP-1 Studio",
        subtitle = "Painel branco de sintetizador, teclas coloridas e fita magnética",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFF8FAFC),
        previewSecondary = Color(0xFFF97316),
        previewBackground = Color(0xFF1C1C1E)
    ),
    CYBERDECK_DOS(
        id = "retro-cyberdeck-dos-92",
        displayName = "Cyberdeck DOS 92",
        subtitle = "Terminal portátil verde-fósforo, prompt C:\\ e teclado bege",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF4ADE80),
        previewSecondary = Color(0xFFA3E635),
        previewBackground = Color(0xFF07120A)
    ),
    FLIPCLOCK_77(
        id = "retro-flipclock-hi-fi-77",
        displayName = "Flip Clock Hi-Fi 77",
        subtitle = "Relógio de folhas mecânico, rádio creme e grade de alto-falante",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFEF4444),
        previewSecondary = Color(0xFFFEF3C7),
        previewBackground = Color(0xFF1C1917)
    ),
    OSCILLOSCOPE(
        id = "retro-oscilloscope-tektronix-74",
        displayName = "Osciloscópio Tek 74",
        subtitle = "Fósforo P31, forma de onda senoidal/Lissajous e knobs giratórios",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFF4ADE80),
        previewSecondary = Color(0xFF22C55E),
        previewBackground = Color(0xFF051409)
    ),
    PAGER_BEEPER(
        id = "retro-pager-beeper-95",
        displayName = "Pager Beeper 95",
        subtitle = "Pager LCD cinza, mensagem paginada e botões de borracha",
        category = UiCategory.RETRO,
        previewPrimary = Color(0xFFA3E635),
        previewSecondary = Color(0xFF94A3B8),
        previewBackground = Color(0xFF1A1C1E)
    ),

    // ======================= 17 MODERN LAYOUTS =======================
    SIMPMUSIC_FLOW(
        id = "modern-simpmusic-flow",
        displayName = "SimpMusic Liquid Flow",
        subtitle = "AMOLED absoluto, ondas líquidas 60 FPS e vidro em camadas",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF8B5CF6),
        previewSecondary = Color(0xFF00E5FF),
        previewBackground = Color(0xFF000000)
    ),
    EDITORIAL_BROADSHEET(
        id = "modern-editorial-broadsheet",
        displayName = "Editorial Broadsheet",
        subtitle = "Revista assimétrica, tipografia serifada e espectro gigante",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFE7E5E4),
        previewSecondary = Color(0xFF16A34A),
        previewBackground = Color(0xFF141311)
    ),
    BENTO_STUDIO(
        id = "modern-bento-studio",
        displayName = "Bento Studio",
        subtitle = "Grade bentô modular com cartões de vidro e métricas ao vivo",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFA3E635),
        previewSecondary = Color(0xFF38BDF8),
        previewBackground = Color(0xFF101418)
    ),
    SPATIAL_VINYL_SHELF(
        id = "modern-spatial-vinyl-shelf",
        displayName = "Spatial Vinyl Shelf",
        subtitle = "Prateleira 3D de capas com perspectiva e reflexo espacial",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFD6B48A),
        previewSecondary = Color(0xFFF5E6D3),
        previewBackground = Color(0xFF1B1511)
    ),
    BRUTALIST_ZINE(
        id = "modern-brutalist-zine",
        displayName = "Brutalist Zine",
        subtitle = "Papel amarelo, tinta preta, bordas grossas e tipografia crua",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFFACC15),
        previewSecondary = Color(0xFF111111),
        previewBackground = Color(0xFFE7E5E4)
    ),
    KARAOKE_STAGE(
        id = "modern-karaoke-stage",
        displayName = "Karaoke Stage",
        subtitle = "Palco escuro, holofotes magenta e letra gigante sincronizada",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFE879F9),
        previewSecondary = Color(0xFF60A5FA),
        previewBackground = Color(0xFF12071A)
    ),
    CAR_HUD(
        id = "modern-car-hud",
        displayName = "Car HUD",
        subtitle = "Painel automotivo, velocidade em BPM e controles de toque grandes",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF22D3EE),
        previewSecondary = Color(0xFFFB923C),
        previewBackground = Color(0xFF080B0F)
    ),
    ZEN_MINIMAL(
        id = "modern-zen-minimal",
        displayName = "Zen Stacked Parallax",
        subtitle = "Cartões empilhados, parallax 3D e silêncio tipográfico",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFE2E8F0),
        previewSecondary = Color(0xFF94A3B8),
        previewBackground = Color(0xFF090B10)
    ),
    CYBER_SAMPLER(
        id = "modern-cyber-sampler",
        displayName = "Cyber Sampler",
        subtitle = "Pads luminosos, waveforms neon e grade de sampler MPC",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFA3E635),
        previewSecondary = Color(0xFFC084FC),
        previewBackground = Color(0xFF0A0A0C)
    ),
    VINYL_LINER(
        id = "modern-vinyl-liner",
        displayName = "Vinyl Liner Notes",
        subtitle = "Capa de disco com créditos, faixa atual e encarte serifado",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFE7D8C3),
        previewSecondary = Color(0xFF8B5E34),
        previewBackground = Color(0xFF17120D)
    ),
    SPATIAL_GLASS(
        id = "modern-spatial-glass",
        displayName = "Spatial Glass",
        subtitle = "visionOS: camadas de vidro flutuantes e profundidade 3D",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF7DD3FC),
        previewSecondary = Color(0xFFE0E7FF),
        previewBackground = Color(0xFF0B1220)
    ),
    WAVEFORM_TIMELINE(
        id = "modern-waveform-timeline",
        displayName = "Waveform Timeline",
        subtitle = "Onda de áudio navegável, marcadores e timeline horizontal",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF38BDF8),
        previewSecondary = Color(0xFFF472B6),
        previewBackground = Color(0xFF0B1020)
    ),
    FM_CONSOLE(
        id = "modern-fm-console",
        displayName = "FM Console",
        subtitle = "Mesa de mixagem com faders, knobs e display de frequência",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF34D399),
        previewSecondary = Color(0xFFFBBF24),
        previewBackground = Color(0xFF101614)
    ),
    KINETIC_POSTER(
        id = "modern-kinetic-poster",
        displayName = "Kinetic Poster",
        subtitle = "Pôster suíço em movimento, blocos de cor e tipografia cinética",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFF43F5E),
        previewSecondary = Color(0xFFFACC15),
        previewBackground = Color(0xFF1A0A0E)
    ),
    AMBIENT_CINEMA(
        id = "modern-ambient-cinema",
        displayName = "Ambient Cinema",
        subtitle = "Capa em tela cheia, letterbox e legenda cinematográfica",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFF2DD4BF),
        previewSecondary = Color(0xFFA78BFA),
        previewBackground = Color(0xFF05080C)
    ),
    TACTILE_SCULPTED(
        id = "modern-tactile-sculpted",
        displayName = "Tactile Sculpted",
        subtitle = "Argila digital, botões macios e sombras difusas",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFF5D0B5),
        previewSecondary = Color(0xFF8B5E4A),
        previewBackground = Color(0xFF231A17)
    ),
    NORDIC_CATALOG(
        id = "modern-nordic-catalog",
        displayName = "Nordic Catalog",
        subtitle = "Catálogo escandinavo, linhas finas e azul glacial",
        category = UiCategory.MODERNO,
        previewPrimary = Color(0xFFE2E8F0),
        previewSecondary = Color(0xFF60A5FA),
        previewBackground = Color(0xFF0F172A)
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
