package com.example.model

enum class StampShape {
    CIRCULAR, RECTANGULAR, OVAL, COMPANY_SEAL, PERSONAL_SEAL, SERRATED_SEAL
}

enum class StampEmblem {
    NONE, STAR, CROWN, SHIELD, EAGLE, SCALE, LEAF
}

enum class InkColorOption(val displayName: String, val colorValue: Long) {
    ROYAL_BLUE("Royal Blue", 0xFF1A3B8B),
    VIOLET("Violet", 0xFF4A154B),
    RED("Red", 0xFFB31312),
    BLACK("Black", 0xFF1C1C1C),
    GREEN("Green", 0xFF14532D)
}

enum class PaperType(val displayName: String) {
    WHITE_OFFICE("White Office"),
    A4_DOCUMENT("A4 Document"),
    CREAM_PAPER("Cream Paper"),
    RECYCLED_PAPER("Recycled Kraft"),
    TEXTURED_PAPER("Textured Parchment"),
    CUSTOM("Custom Photo")
}

enum class FontStyle(val displayName: String) {
    CLASSIC_SERIF("Classic Serif"),
    MODERN_SANS("Modern Sans"),
    BOLD_BLOCK("Bold Block"),
    ELEGANT_SCRIPT("Elegant Script")
}

data class StampConfig(
    val title: String = "Official Approval",
    val shape: StampShape = StampShape.COMPANY_SEAL,
    val textTop: String = "STAMPCRAFT OFFICIAL SEAL",
    val textBottom: String = "VERIFIED DOCUMENT",
    val textCenter: String = "APPROVED",
    val subText: String = "ID: #9842-AX",
    val emblem: StampEmblem = StampEmblem.STAR,
    val inkColor: InkColorOption = InkColorOption.ROYAL_BLUE,
    val inkDensity: Float = 0.88f,
    val inkOpacity: Float = 0.92f,
    val inkBleeding: Float = 0.38f,
    val edgeRoughness: Float = 0.42f,
    val pressureIntensity: Float = 0.78f,
    val inkDistribution: Float = 0.82f,
    val textureStrength: Float = 0.55f,
    val rotation: Float = -2.5f,
    val stampSize: Float = 1.0f,
    val borderThickness: Float = 6.5f,
    val letterSpacing: Float = 2.0f,
    val fontStyle: FontStyle = FontStyle.CLASSIC_SERIF,
    val paperType: PaperType = PaperType.CREAM_PAPER,
    val customPhotoUri: String? = null,
    val randomSeed: Long = 42L,
    val isCleanPreview: Boolean = false // Before/After toggle
) {
    companion object {
        val presets = listOf(
            StampConfig(
                title = "Bengali Marriage Registrar (কাজি ও নিকাহ সিল)",
                shape = StampShape.RECTANGULAR,
                textTop = "নিকাহ ও তালাক নিবন্ধক কার্যালয়",
                textBottom = "থানা: মুরাদনগর, কুমিল্লা",
                textCenter = "মোহাম্মদ আব্দুল হামিদ",
                subText = "বিবাহ ও তালাক নিবন্ধক (ই.বি.)",
                emblem = StampEmblem.NONE,
                inkColor = InkColorOption.ROYAL_BLUE,
                rotation = 1.0f
            ),
            StampConfig(
                title = "Medical Doctor Prescription Stamp",
                shape = StampShape.RECTANGULAR,
                textTop = "DHAKA MEDICAL COLLEGE & HOSPITAL",
                textBottom = "MBBS, FCPS (MEDICINE)",
                textCenter = "DR. FARIHA TASNIM",
                subText = "REG. NO: A-45210",
                emblem = StampEmblem.NONE,
                inkColor = InkColorOption.VIOLET,
                rotation = -1.5f
            ),
            StampConfig(
                title = "Bank PAID Official Stamp",
                shape = StampShape.RECTANGULAR,
                textTop = "NATIONAL BANK OF BANGLADESH",
                textBottom = "PRINCIPAL BRANCH, DHAKA",
                textCenter = "PAID",
                subText = "DATE: 02 DEC 2026",
                emblem = StampEmblem.NONE,
                inkColor = InkColorOption.RED,
                rotation = 2.0f
            ),
            StampConfig(
                title = "Bengali Business Seal (বাংলা সিল)",
                shape = StampShape.RECTANGULAR,
                textTop = "মেসার্স শিশু মিয়া এন্ড সন্স",
                textBottom = "চন্দনাইল, মুরাদনগর, কুমিল্লা",
                textCenter = "প্রোঃ মোঃ মহিউদ্দিন",
                subText = "মোবাইল: 01736645633",
                emblem = StampEmblem.NONE,
                inkColor = InkColorOption.ROYAL_BLUE,
                rotation = 1.5f
            ),
            StampConfig(
                title = "Serrated Notary Seal",
                shape = StampShape.SERRATED_SEAL,
                textTop = "COMMONWEALTH OF MASSACHUSETTS",
                textBottom = "LICENSED SITE PROFESSIONAL",
                textCenter = "NOTARY PUBLIC\nNO. 98420",
                subText = "REGISTERED SEAL",
                emblem = StampEmblem.CROWN,
                inkColor = InkColorOption.BLACK
            ),
            StampConfig(
                title = "Company Corporate Seal",
                shape = StampShape.COMPANY_SEAL,
                textTop = "GLOBAL ENTERPRISES INC.",
                textBottom = "AUTHORIZED SIGNATURE",
                textCenter = "CONFIDENTIAL",
                subText = "EST. 2024",
                emblem = StampEmblem.SHIELD,
                inkColor = InkColorOption.ROYAL_BLUE
            )
        )
    }
}
