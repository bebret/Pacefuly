package com.example.pacefuly.feature.vault.data

/** Semua koleksi yang bisa didapat. Urutan tetap supaya tampilan konsisten. */
object VaultCatalog {

    val items: List<VaultCollectible> = listOf(
        VaultCollectible(
            id = "char_mochi",
            name = "Mochi",
            kind = VaultKind.Character,
            rarity = VaultRarity.Common,
            emoji = "🐱",
            description = "Kucing tenang yang suka rebahan di dekat laptopmu.",
        ),
        VaultCollectible(
            id = "char_boba",
            name = "Boba",
            kind = VaultKind.Character,
            rarity = VaultRarity.Common,
            emoji = "🐻",
            description = "Beruang kecil yang selalu membawa teh hangat.",
        ),
        VaultCollectible(
            id = "char_kumo",
            name = "Kumo",
            kind = VaultKind.Character,
            rarity = VaultRarity.Rare,
            emoji = "☁️",
            description = "Awan lembut yang menemani kamu menarik napas.",
        ),
        VaultCollectible(
            id = "char_hoshi",
            name = "Hoshi",
            kind = VaultKind.Character,
            rarity = VaultRarity.Epic,
            emoji = "🦊",
            description = "Rubah bintang yang muncul saat kamu melangkah pelan-pelan.",
        ),

        VaultCollectible(
            id = "item_teh",
            name = "Teh Hangat",
            kind = VaultKind.Item,
            rarity = VaultRarity.Common,
            emoji = "☕",
            description = "Secangkir kehangatan untuk jeda singkat.",
        ),
        VaultCollectible(
            id = "item_lilin",
            name = "Lilin Senja",
            kind = VaultKind.Item,
            rarity = VaultRarity.Common,
            emoji = "🕯️",
            description = "Cahaya kecil yang menemani senja.",
        ),
        VaultCollectible(
            id = "item_kaktus",
            name = "Kaktus Kecil",
            kind = VaultKind.Item,
            rarity = VaultRarity.Rare,
            emoji = "🪴",
            description = "Tumbuh pelan, tapi nggak pernah menyerah.",
        ),
        VaultCollectible(
            id = "item_bulan",
            name = "Bulan Genggam",
            kind = VaultKind.Item,
            rarity = VaultRarity.Epic,
            emoji = "🌙",
            description = "Bulan mungil yang bisa kamu simpan di saku.",
        ),

        VaultCollectible(
            id = "banner_fajar",
            name = "Fajar Pelan",
            kind = VaultKind.Banner,
            rarity = VaultRarity.Common,
            emoji = "🌅",
            description = "Warna langit saat hari baru mulai.",
        ),
        VaultCollectible(
            id = "banner_hujan",
            name = "Hujan Rintik",
            kind = VaultKind.Banner,
            rarity = VaultRarity.Common,
            emoji = "🌧️",
            description = "Suara hujan yang bikin pikiran adem.",
        ),
        VaultCollectible(
            id = "banner_bintang",
            name = "Taman Bintang",
            kind = VaultKind.Banner,
            rarity = VaultRarity.Rare,
            emoji = "🌌",
            description = "Taman tempat bintang-bintang bersantai.",
        ),
        VaultCollectible(
            id = "banner_pelangi",
            name = "Pelangi Lembut",
            kind = VaultKind.Banner,
            rarity = VaultRarity.Epic,
            emoji = "🌈",
            description = "Pelangi setelah hari yang terasa berat.",
        ),

        VaultCollectible(
            id = "frame_embun",
            name = "Bingkai Embun",
            kind = VaultKind.Frame,
            rarity = VaultRarity.Common,
            emoji = "💧",
            description = "Bingkai jernih dengan tetes pagi.",
        ),
        VaultCollectible(
            id = "frame_kertas",
            name = "Bingkai Kertas",
            kind = VaultKind.Frame,
            rarity = VaultRarity.Common,
            emoji = "📜",
            description = "Sederhana, hangat, seperti catatan tangan.",
        ),
        VaultCollectible(
            id = "frame_kristal",
            name = "Bingkai Kristal",
            kind = VaultKind.Frame,
            rarity = VaultRarity.Rare,
            emoji = "💎",
            description = "Berkilau lembut, tidak menyilaukan.",
        ),
        VaultCollectible(
            id = "frame_aurora",
            name = "Bingkai Aurora",
            kind = VaultKind.Frame,
            rarity = VaultRarity.Epic,
            emoji = "✨",
            description = "Cahaya utara yang menari pelan-pelan.",
        ),
    )

    val byId: Map<String, VaultCollectible> = items.associateBy { it.id }

    fun ofKind(kind: VaultKind): List<VaultCollectible> = items.filter { it.kind == kind }
}
