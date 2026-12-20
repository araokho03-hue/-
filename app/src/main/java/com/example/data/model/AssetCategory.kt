package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.AccentAmFilters
import com.example.ui.theme.AccentAmRandom
import com.example.ui.theme.AccentBlackScreen
import com.example.ui.theme.AccentFonts
import com.example.ui.theme.AccentPolarr
import com.example.ui.theme.AccentRapFx
import com.example.ui.theme.AccentTextMotion
import com.example.ui.theme.AccentVideos
import com.example.ui.theme.AccentWallpapers
import com.example.ui.theme.AccentXml

enum class AssetCategory(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val defaultFormat: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val icon: ImageVector,
    @param:DrawableRes val coverRes: Int
) {
    FONTS(
        id = "fonts",
        titleAr = "خطوط نادرة",
        subtitleAr = "خطوط عربية وإنجليزية مميزة",
        defaultFormat = "TTF / OTF",
        accentColor = AccentFonts,
        secondaryColor = Color(0xFF4C1D95),
        icon = Icons.Rounded.TextFields,
        coverRes = R.drawable.img_pack_type_xml
    ),
    XML(
        id = "xml",
        titleAr = "مشاريع XML",
        subtitleAr = "مشاريع جاهزة للتعديل",
        defaultFormat = "XML",
        accentColor = AccentXml,
        secondaryColor = Color(0xFF0C4A6E),
        icon = Icons.Rounded.Code,
        coverRes = R.drawable.img_pack_type_xml
    ),
    AM_FILTERS(
        id = "am_filters",
        titleAr = "فلاتر Alight Motion",
        subtitleAr = "فلاتر وتأثيرات متنوعة",
        defaultFormat = "XML / CC",
        accentColor = AccentAmFilters,
        secondaryColor = Color(0xFF831843),
        icon = Icons.Rounded.ColorLens,
        coverRes = R.drawable.img_pack_filters
    ),
    POLARR(
        id = "polarr",
        titleAr = "فلاتر Polarr",
        subtitleAr = "فلاتر احترافية للصور",
        defaultFormat = "QR / PNG",
        accentColor = AccentPolarr,
        secondaryColor = Color(0xFF134E4A),
        icon = Icons.Rounded.BlurOn,
        coverRes = R.drawable.img_pack_filters
    ),
    TEXT_MOTION(
        id = "text_motion",
        titleAr = "حركات نصوص نادرة",
        subtitleAr = "تأثيرات وحركات نصية مميزة",
        defaultFormat = "XML",
        accentColor = AccentTextMotion,
        secondaryColor = Color(0xFF7C2D12),
        icon = Icons.Rounded.AutoAwesome,
        coverRes = R.drawable.img_pack_type_xml
    ),
    WALLPAPERS(
        id = "wallpapers",
        titleAr = "خلفيات للتصميم",
        subtitleAr = "خلفيات عالية الجودة",
        defaultFormat = "4K PNG",
        accentColor = AccentWallpapers,
        secondaryColor = Color(0xFF312E81),
        icon = Icons.Rounded.Wallpaper,
        coverRes = R.drawable.img_hero_studio
    ),
    VIDEOS(
        id = "videos",
        titleAr = "فيديوهات بدون حقوق",
        subtitleAr = "مقاطع فيديو مناسبة للمونتاج",
        defaultFormat = "MP4 60FPS",
        accentColor = AccentVideos,
        secondaryColor = Color(0xFF064E3B),
        icon = Icons.Rounded.VideoLibrary,
        coverRes = R.drawable.img_hero_studio
    ),
    BLACK_SCREEN(
        id = "black_screen",
        titleAr = "ملحقات الشاشة السوداء",
        subtitleAr = "عناصر وخامات جاهزة للتصميم",
        defaultFormat = "MP4 / MOV",
        accentColor = AccentBlackScreen,
        secondaryColor = Color(0xFF1E293B),
        icon = Icons.Rounded.MovieFilter,
        coverRes = R.drawable.img_pack_motion
    ),
    RAP_FX(
        id = "rap_fx",
        titleAr = "تأثيرات راب نادرة",
        subtitleAr = "تأثيرات خاصة بتصاميم الراب",
        defaultFormat = "XML / CC",
        accentColor = AccentRapFx,
        secondaryColor = Color(0xFF78350F),
        icon = Icons.Rounded.GraphicEq,
        coverRes = R.drawable.img_pack_motion
    ),
    AM_RANDOM(
        id = "am_random",
        titleAr = "حركات عشوائية Alight Motion",
        subtitleAr = "حركات وانتقالات متنوعة",
        defaultFormat = "XML",
        accentColor = AccentAmRandom,
        secondaryColor = Color(0xFF581C87),
        icon = Icons.Rounded.Shuffle,
        coverRes = R.drawable.img_pack_motion
    );

    companion object {
        fun fromId(id: String): AssetCategory {
            return entries.firstOrNull { it.id == id } ?: FONTS
        }
    }
}
