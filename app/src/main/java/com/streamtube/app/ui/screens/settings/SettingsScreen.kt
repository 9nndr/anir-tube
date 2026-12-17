package com.streamtube.app.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwipeVertical
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import com.streamtube.app.AppContainer
import y.y.R
import y.y.BuildConfig
import com.streamtube.app.data.backup.FullBackup
import com.streamtube.app.data.backup.SubscriptionFormats
import com.streamtube.app.data.prefs.ACCENTS
import com.streamtube.app.data.prefs.AppSettings
import com.streamtube.app.data.prefs.K
import com.streamtube.app.data.prefs.SbCategory
import com.streamtube.app.data.prefs.SegmentAction
import com.streamtube.app.data.services.SponsorBlock
import com.streamtube.app.ui.AppActions
import com.streamtube.app.ui.LocalActions
import com.streamtube.app.ui.LocalContainer
import com.streamtube.app.ui.LocalSettings
import com.streamtube.app.ui.components.AppLogo
import com.streamtube.app.ui.components.BackTopBar
import com.streamtube.app.ui.components.StateMessage
import com.streamtube.app.ui.theme.StreamTubeTheme
import com.streamtube.app.util.Format
import com.streamtube.app.util.speed
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsCategory(val key: String, val title: String, val summary: String, val icon: ImageVector)

private fun settingsCategories(context: Context) = listOf(
    SettingsCategory("general", context.getString(R.string.settings_category_general), context.getString(R.string.settings_category_general_summary), Icons.Outlined.Palette),
    SettingsCategory("content", context.getString(R.string.settings_category_content), context.getString(R.string.settings_category_content_summary), Icons.Outlined.Visibility),
    SettingsCategory("player", context.getString(R.string.settings_category_player), context.getString(R.string.settings_category_player_summary), Icons.Outlined.PlayCircle),
    SettingsCategory("gestures", context.getString(R.string.settings_category_gestures), context.getString(R.string.settings_category_gestures_summary), Icons.Outlined.SwipeVertical),
    SettingsCategory("captions", context.getString(R.string.settings_category_captions), context.getString(R.string.settings_category_captions_summary), Icons.Outlined.ClosedCaption),
    SettingsCategory("shorts", context.getString(R.string.settings_category_shorts), context.getString(R.string.settings_category_shorts_summary), com.streamtube.app.ui.icons.AppIcons.ShortsOutlined),
    SettingsCategory("sponsorblock", context.getString(R.string.settings_category_sponsorblock), context.getString(R.string.settings_category_sponsorblock_summary), Icons.Outlined.Block),
    SettingsCategory("ryd", context.getString(R.string.settings_category_ryd), context.getString(R.string.settings_category_ryd_summary), Icons.Outlined.ThumbDown),
    SettingsCategory("dearrow", context.getString(R.string.settings_category_dearrow), context.getString(R.string.settings_category_dearrow_summary), Icons.Outlined.Title),
    SettingsCategory("downloads", context.getString(R.string.settings_category_downloads), context.getString(R.string.settings_category_downloads_summary), Icons.Outlined.Download),
    SettingsCategory("privacy", context.getString(R.string.settings_category_privacy), context.getString(R.string.settings_category_privacy_summary), Icons.Outlined.PrivacyTip),
)

private val QUALITIES = listOf(0 to "تلقائي", 2160 to "2160p (4K)", 1440 to "1440p", 1080 to "1080p", 720 to "720p", 480 to "480p", 360 to "360p", 240 to "240p", 144 to "144p")
private val DL_QUALITIES = listOf(2160 to "2160p (4K)", 1440 to "1440p", 1080 to "1080p", 720 to "720p", 480 to "480p", 360 to "360p")
private val LANGUAGES = listOf(
    "" to "", "en" to "English", "es" to "Español", "fr" to "Français", "de" to "Deutsch", "it" to "Italiano",
    "pt" to "Português", "ru" to "Русский", "uk" to "Українська", "pl" to "Polski", "nl" to "Nederlands", "tr" to "Türkçe",
    "ar" to "العربية", "hi" to "हिन्दी", "ja" to "日本語", "ko" to "한국어", "zh-CN" to "中文 (简体)", "zh-TW" to "中文 (繁體)",
    "id" to "Bahasa Indonesia", "vi" to "Tiếng Việt", "th" to "ไทย",
)
private val REGION_CODES = listOf(
    "", "US", "GB", "IN", "CA", "AU", "DE", "FR", "ES", "IT", "NL", "PL", "SE", "BR", "MX",
    "AR", "JP", "KR", "TW", "RU", "UA", "TR", "ID", "PH", "VN", "TH", "EG", "SA", "ZA", "NG",
)

/** What a settings page needs to change things. */
class SettingsEnv(
    val c: AppContainer,
    val actions: AppActions,
    val scope: CoroutineScope,
    val context: Context,
    val pickImport: () -> Unit,
    val pickRestore: () -> Unit,
    val export: (ExportKind) -> Unit,
) {
    fun <T> set(key: Preferences.Key<T>, value: T) { scope.launch { c.settings.set(key, value) } }
    fun copy(label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) actions.toast("تم نسخ $label")
    }
}

enum class ExportKind(val fileName: String, val mime: String) {
    NewPipe("newpipe_subscriptions.json", "application/json"),
    Opml("subscriptions.opml", "text/x-opml"),
    Takeout("subscriptions.csv", "text/csv"),
    Full("streamtube_backup.json", "application/json"),
}

private fun qualityIndex(list: List<Pair<Int, String>>, v: Int) = list.indexOfFirst { it.first == v }.coerceAtLeast(0)
private fun <T> idx(list: List<Pair<T, String>>, v: T) = list.indexOfFirst { it.first == v }.coerceAtLeast(0)

/** Settings items of one category, built from the current settings. */
fun categoryItems(key: String, s: AppSettings, env: SettingsEnv): List<PrefItem> = when (key) {
    "general" -> generalItems(s, env)
    "content" -> contentItems(s, env)
    "player" -> playerItems(s, env)
    "gestures" -> gestureItems(s, env)
    "captions" -> captionItems(s, env)
    "shorts" -> shortsItems(s, env)
    "sponsorblock" -> sponsorBlockItems(s, env)
    "ryd" -> rydItems(s, env)
    "dearrow" -> deArrowItems(s, env)
    "downloads" -> downloadItems(s, env)
    "privacy" -> privacyItems(s, env)
    "backup" -> backupItems(env)
    "network" -> networkItems(s, env)
    "about" -> aboutItems(s, env)
    else -> emptyList()
}

private fun generalItems(s: AppSettings, e: SettingsEnv): List<PrefItem> {
    val context = e.context
    val appLocale = context.resources.configuration.locales[0]
    val themes = listOf("system" to "اتباع النظام", "light" to "فاتح", "dark" to "داكن")
    val starts = listOf("home" to "الرئيسية", "shorts" to "Shorts", "subscriptions" to "الاشتراكات", "library" to "أنت")
    val columns = listOf(0 to "تلقائي", 1 to "عمود واحد", 2 to "عمودان", 3 to "3 أعمدة", 4 to "4 أعمدة")
    return listOf(
        PrefItem.Group("المظهر"),
        PrefItem.Choice("السمة", themes.map { it.second }, idx(themes, s.theme)) { e.set(K.theme, themes[it].first) },
        PrefItem.Choice("حجم الشاشة", (10..100 step 10).map { "$it%" }, ((s.uiScalePercent / 10) - 1).coerceIn(0, 9), description = "يصغّر واجهة التطبيق كله بالنسبة التي تختارها.") { e.set(K.uiScalePercent, (it + 1) * 10) },
        PrefItem.Toggle("سمة داكنة سوداء نقية", "يستخدم خلفيات سوداء حقيقية، ما يوفّر الطاقة على شاشات OLED", "يستخدم الرمادي الداكن الخاص بيوتيوب", s.amoled, enabled = s.theme != "light") { e.set(K.amoled, it) },
        PrefItem.Toggle(
            "ألوان Material You", "تأتي الألوان من خلفية الشاشة", "يستخدم لون التمييز أدناه",
            s.dynamicColor, enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        ) { e.set(K.dynamicColor, it) },
        PrefItem.Custom("لون التمييز", ACCENTS.joinToString(" ") { it.second }) {
            AccentPicker(ACCENTS, s.accent, enabled = !s.dynamicColor) { e.set(K.accent, it) }
        },
        PrefItem.Toggle("صور مصغّرة مستديرة الزوايا", "للصور المصغّرة زوايا مستديرة", "تصل الصور المصغّرة إلى حواف الشاشة", s.roundedThumbnails) { e.set(K.roundedThumbnails, it) },
        PrefItem.Group("التخطيط"),
        PrefItem.Choice("صفحة البدء", starts.map { it.second }, idx(starts, s.startPage), description = "علامة التبويب التي يفتح عليها أنير تيوب.") { e.set(K.startPage, starts[it].first) },
        PrefItem.Choice("أعمدة الشبكة", columns.map { it.second }, idx(columns, s.gridColumns), description = "يضع تلقائياً أكبر عدد من الأعمدة يسمح به عرض الشاشة.") { e.set(K.gridColumns, columns[it].first) },
        PrefItem.Toggle("تسميات شريط التنقل", "تظهر التسميات أسفل الأيقونات", "تظهر الأيقونات فقط", s.showNavLabels) { e.set(K.showNavLabels, it) },
        PrefItem.Group(context.getString(R.string.settings_language_group)),
        PrefItem.Action(
            context.getString(R.string.settings_app_language),
            context.getString(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) R.string.settings_app_language_picker else R.string.settings_app_language_system),
            icon = Icons.Outlined.Translate,
            enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val uri = Uri.fromParts("package", context.packageName, null)
                try {
                    context.startActivity(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, uri))
                } catch (_: ActivityNotFoundException) {
                    e.actions.toast(context.getString(R.string.settings_app_language_unavailable))
                }
            }
        },
        PrefItem.Choice(
            context.getString(R.string.settings_youtube_language),
            LANGUAGES.map { (code, name) -> if (code.isEmpty()) context.getString(R.string.settings_device_language) else name },
            idx(LANGUAGES, s.contentLanguage), description = context.getString(R.string.settings_youtube_language_summary),
            icon = Icons.Outlined.Translate,
        ) { e.set(K.contentLanguage, LANGUAGES[it].first) },
        PrefItem.Choice(
            context.getString(R.string.settings_region),
            REGION_CODES.map { code ->
                if (code.isEmpty()) context.getString(R.string.settings_automatic)
                else Locale.Builder().setRegion(code).build().getDisplayCountry(appLocale)
            },
            REGION_CODES.indexOf(s.region).coerceAtLeast(0), description = context.getString(R.string.settings_region_summary),
            icon = Icons.Outlined.Public,
        ) { e.set(K.region, REGION_CODES[it]) },
    )
}

private fun contentItems(s: AppSettings, e: SettingsEnv): List<PrefItem> {
    val feeds = listOf("foryou" to "لك", "subscriptions" to "الاشتراكات فقط")
    return listOf(
        PrefItem.Group("الرئيسية"),
        PrefItem.Choice(
            "خلاصة الصفحة الرئيسية", feeds.map { it.second }, idx(feeds, s.homeFeed),
            optionDescriptions = listOf("مرتبط بما تشاهده، ممزوجاً بتحميلات جديدة من الاشتراكات", "أحدث الفيديوهات فقط من القنوات التي تتابعها"),
        ) { e.set(K.homeFeed, feeds[it].first) },
        PrefItem.Toggle("إخفاء شرائح الاستكشاف", "تُظهر الرئيسية «الكل» و«تم تحميله مؤخراً» فقط", "تُظهر الرئيسية: الألعاب والموسيقى والبودكاست والبث المباشر والأفلام", s.hideExplore) { e.set(K.hideExplore, it) },
        PrefItem.Group("الفيديوهات المخفية"),
        PrefItem.Toggle("إخفاء Shorts", "Shorts مخفية من الخلاصات والبحث ورفّ Shorts", "تظهر Shorts", s.hideShorts) { e.set(K.hideShorts, it) },
        PrefItem.Toggle("إخفاء زر Shorts", "تتم إزالة علامة تبويب Shorts من شريط التنقل", "تظهر علامة تبويب Shorts", s.hideShortsNavButton) { e.set(K.hideShortsNavButton, it) },
        PrefItem.Toggle("إخفاء البث المباشر", "البث المباشر مخفي من الخلاصات", "يظهر البث المباشر", s.hideLive) { e.set(K.hideLive, it) },
        PrefItem.Toggle("إخفاء القادمة / العروض الأولى", "الفيديوهات المجدولة مخفية", "تظهر الفيديوهات المجدولة", s.hideUpcoming) { e.set(K.hideUpcoming, it) },
        PrefItem.Toggle("إخفاء الفيديوهات التي شاهدتها", "الفيديوهات في سجلّك مخفية من الخلاصات", "تُظهر الفيديوهات التي شاهدتها شريط تقدم", s.hideWatched) { e.set(K.hideWatched, it) },
        PrefItem.Group("تفاصيل الفيديو"),
        PrefItem.Toggle("إخفاء صور القنوات", "لا تُظهر الخلاصات صور القنوات", "تظهر صور القنوات", s.hideChannelAvatars) { e.set(K.hideChannelAvatars, it) },
        PrefItem.Toggle("إخفاء أعداد المشاهدات", "أعداد المشاهدات مخفية", "تظهر أعداد المشاهدات", s.hideViewCounts) { e.set(K.hideViewCounts, it) },
        PrefItem.Toggle("إخفاء أعداد المشتركين", "أعداد المشتركين مخفية", "تظهر أعداد المشتركين", s.hideSubscriberCounts) { e.set(K.hideSubscriberCounts, it) },
        PrefItem.Group("صفحة المشاهدة"),
        PrefItem.Toggle("إخفاء التعليقات", "قسم التعليقات مخفي", "تظهر التعليقات", s.hideComments) { e.set(K.hideComments, it) },
        PrefItem.Toggle("إخفاء الفيديوهات ذات الصلة", "لا توجد اقتراحات أسفل الفيديو", "تظهر الفيديوهات ذات الصلة", s.hideRelated) { e.set(K.hideRelated, it) },
        PrefItem.Toggle("إخفاء الوصف", "صندوق الوصف مخفي", "يظهر صندوق الوصف", s.hideDescription) { e.set(K.hideDescription, it) },
        PrefItem.Toggle("إخفاء الفصول", "الفصول مخفية من الصفحة وشريط التقديم", "تظهر الفصول", s.hideChapters) { e.set(K.hideChapters, it) },
        PrefItem.Group("عوامل التصفية"),
        PrefItem.Custom("الكلمات المفتاحية المحظورة", s.blockedKeywords.joinToString(" ")) { BlockedKeywords(s, e) },
        PrefItem.Custom("القنوات المحظورة", "unblock") { BlockedChannels(e) },
        PrefItem.Action(
            "الفيديوهات المعلّمة بـ «غير مهتم»",
            if (s.notInterested.isEmpty()) "لا شيء" else "${s.notInterested.size} مخفية من خلاصاتك. انقر لإظهارها مجدداً.",
            Icons.Outlined.RestartAlt,
        ) {
            if (s.notInterested.isNotEmpty()) { e.set(K.notInterested, emptySet()); e.actions.toast("يمكن أن تظهر تلك الفيديوهات في خلاصاتك مجدداً") }
        },
    )
}

private fun playerItems(s: AppSettings, e: SettingsEnv): List<PrefItem> {
    val codecs = listOf("auto" to "تلقائي", "av1" to "AV1", "vp9" to "VP9", "h264" to "H.264 (AVC)")
    val timeouts = listOf(2, 3, 4, 5, 8)
    val miniPlayers = listOf("classic" to "شريط مثبّت (كلاسيكي)", "youtube" to "نافذة عائمة (يوتيوب)")
    return listOf(
        PrefItem.Group("الجودة"),
        PrefItem.Choice("الجودة الافتراضية على Wi-Fi", QUALITIES.map { it.second }, qualityIndex(QUALITIES, s.qualityWifi), description = "أقصى دقة لبدء الفيديوهات بها.") { e.set(K.qualityWifi, QUALITIES[it].first) },
        PrefItem.Choice("الجودة الافتراضية على بيانات الجوال", QUALITIES.map { it.second }, qualityIndex(QUALITIES, s.qualityMobile)) { e.set(K.qualityMobile, QUALITIES[it].first) },
        PrefItem.Toggle("تذكّر آخر جودة", "تصبح الجودة التي تختارها هي الافتراضية", "يبدأ كل فيديو بالجودة الافتراضية", s.rememberQuality) { e.set(K.rememberQuality, it) },
        PrefItem.Choice(
            "برنامج الترميز المفضّل", codecs.map { it.second }, idx(codecs, s.preferredCodec),
            optionDescriptions = listOf("يختار ما يفكّ جهازك ترميزه بشكل أفضل", "أفضل جودة مقابل الحجم؛ يحتاج إلى دعم العتاد لتشغيل سلس", "مدعوم على نطاق واسع، حتى 4K", "الأكثر توافقاً، بحد أقصى 1080p، وأقل استهلاكاً للبطارية"),
        ) { e.set(K.preferredCodec, codecs[it].first) },
        PrefItem.Group("التشغيل"),
        floatChoice("السرعة الافتراضية", SPEEDS, s.defaultSpeed, { Format.speed(it) }) { e.set(K.defaultSpeed, it) },
        PrefItem.Toggle("تذكّر السرعة لكل قناة", "تحتفظ كل قناة بالسرعة التي استخدمتها آخر مرة", "يبدأ كل فيديو بالسرعة الافتراضية", s.rememberSpeedPerChannel) { e.set(K.rememberSpeedPerChannel, it) },
        PrefItem.Toggle("تشغيل الفيديو التالي تلقائياً", "يُشغَّل الفيديو التالي في قائمة الانتظار أو «التالي»", "يتوقف التشغيل عند النهاية", s.autoplayNext) { e.set(K.autoplayNext, it) },
        PrefItem.Toggle("بطاقات شاشة النهاية", "تظهر فيديوهات المنشئ المقترحة وقناته في الثواني الأخيرة", "بطاقات شاشة النهاية مخفية", s.showEndScreens) { e.set(K.showEndScreens, it) },
        PrefItem.Toggle("تكرار الفيديوهات افتراضياً", "تتكرر الفيديوهات", "تُشغَّل الفيديوهات مرة واحدة", s.loop) { e.set(K.loop, it) },
        PrefItem.Toggle("الاستئناف من حيث توقفت", "تستمر الفيديوهات من حيث توقفت", "تبدأ الفيديوهات من البداية", s.resumePlayback) { e.set(K.resumePlayback, it) },
        PrefItem.Toggle("الصوت فقط افتراضياً", "تبدأ الفيديوهات كصوت، لتوفير البيانات", "تبدأ الفيديوهات بالصورة", s.audioOnly) { e.set(K.audioOnly, it) },
        PrefItem.Toggle("فرض الصوت الأصلي", "يشغّل اللغة الأصلية بدلاً من المسارات المدبلجة تلقائياً", "يستخدم المسار الصوتي الافتراضي ليوتيوب", s.forceOriginalAudio) { e.set(K.forceOriginalAudio, it) },
        PrefItem.Group("الخلفية وصورة داخل صورة"),
        PrefItem.Toggle("التشغيل في الخلفية", "يستمر التشغيل مع إطفاء الشاشة أو في تطبيقات أخرى", "يتوقف مؤقتاً عند مغادرة التطبيق", s.backgroundPlay) { e.set(K.backgroundPlay, it) },
        PrefItem.Toggle("صورة داخل صورة", "مغادرة التطبيق أثناء التشغيل تفتح نافذة صغيرة", "مغادرة التطبيق لا تفتح نافذة", s.autoPip) { e.set(K.autoPip, it) },
        PrefItem.Group("تخطيط المشغّل"),
        PrefItem.Toggle("التدوير لملء الشاشة", "تدوير الهاتف جانباً يفتح ملء الشاشة", "يفتح ملء الشاشة من زره فقط", s.rotateToFullscreen) { e.set(K.rotateToFullscreen, it) },
        PrefItem.Choice("إخفاء عناصر التحكم بعد", timeouts.map { "$it ثانية" }, timeouts.indexOf(s.controlsTimeoutSec).coerceAtLeast(1)) { e.set(K.controlsTimeoutSec, timeouts[it]) },
        PrefItem.Toggle("إظهار عنوان الفيديو في المشغّل", "يظهر العنوان في الزاوية العلوية من المشغّل", "لا يُظهر المشغّل أي عنوان", s.showTitleInPlayer) { e.set(K.showTitleInPlayer, it) },
        PrefItem.Toggle("صور معاينة شريط التقديم", "يُظهر سحب شريط التقديم إطار معاينة", "يُظهر السحب الوقت فقط", s.seekbarThumbnails) { e.set(K.seekbarThumbnails, it) },
        PrefItem.Toggle("الفصول على شريط التقديم", "ينقسم شريط التقديم عند الفصول", "شريط التقديم خط واحد", s.seekbarChapters) { e.set(K.seekbarChapters, it) },
    )
}

private fun gestureItems(s: AppSettings, e: SettingsEnv): List<PrefItem> {
    val seeks = listOf(5, 10, 15, 20, 30)
    return listOf(
        PrefItem.Group("النقرات"),
        PrefItem.Choice("النقر المزدوج للتقديم والرجوع", seeks.map { "$it ثانية" }, seeks.indexOf(s.doubleTapSeekSec).coerceAtLeast(1), description = "انقر نقراً مزدوجاً على الجانب الأيسر أو الأيمن من المشغّل للرجوع أو التقديم. انقر مجدداً لإضافة المزيد.") { e.set(K.doubleTapSeekSec, seeks[it]) },
        PrefItem.Toggle("الضغط المطوّل للسرعة", "المس المشغّل مطولاً للتشغيل بشكل أسرع", "الضغط المطوّل لا يفعل شيئاً", s.holdForSpeed) { e.set(K.holdForSpeed, it) },
        floatChoice("سرعة الضغط المطوّل", HOLD_SPEEDS, s.holdSpeed, { Format.speed(it) }, enabled = s.holdForSpeed) { e.set(K.holdSpeed, it) },
        PrefItem.Group("عناصر تحكم التمرير (ملء الشاشة)"),
        PrefItem.Toggle("التمرير للسطوع", "مرّر لأعلى أو لأسفل على الجانب الأيسر لتغيير السطوع", "التمرير على الجانب الأيسر لا يفعل شيئاً", s.swipeBrightness) { e.set(K.swipeBrightness, it) },
        PrefItem.Toggle("التمرير لمستوى الصوت", "مرّر لأعلى أو لأسفل على الجانب الأيمن لتغيير مستوى الصوت", "التمرير على الجانب الأيمن لا يفعل شيئاً", s.swipeVolume) { e.set(K.swipeVolume, it) },
        PrefItem.Toggle("مرّر لأسفل للخروج من ملء الشاشة", "التمرير لأسفل في المنتصف يخرج من ملء الشاشة", "استخدم الزر للخروج من ملء الشاشة", s.swipeToDismissFullscreen) { e.set(K.swipeToDismissFullscreen, it) },
    )
}

private fun captionItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Toggle("التسميات التوضيحية مفعّلة افتراضياً", "تُفعَّل التسميات التوضيحية عندما يحتوي الفيديو عليها", "فعّل التسميات التوضيحية من المشغّل", s.captionsByDefault) { e.set(K.captionsByDefault, it) },
    PrefItem.Choice("اللغة المفضّلة", LANGUAGES.map { if (it.first.isEmpty()) "نفس التطبيق" else it.second }, idx(LANGUAGES, s.captionLanguage), description = "يُستخدم عند تفعيل التسميات التوضيحية تلقائياً. وتُستخدم التسميات المُنشأة تلقائياً إذا لم توجد أخرى.") { e.set(K.captionLanguage, LANGUAGES[it].first) },
    floatChoice("حجم التسميات التوضيحية", CAPTION_SIZES, s.captionScale, { if (it == 1f) "100% (الافتراضي)" else "${(it * 100).toInt()}%" }) { e.set(K.captionScale, it) },
    PrefItem.Toggle("خلفية التسميات التوضيحية", "تظهر التسميات التوضيحية على صندوق داكن", "التسميات التوضيحية لها حدود وبدون صندوق", s.captionBackground) { e.set(K.captionBackground, it) },
    PrefItem.Custom("معاينة", "") { CaptionPreview(s) },
)

private fun shortsItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Toggle("تشغيل التالي تلقائياً", "يُشغَّل Short التالي عند انتهاء الحالي", "تتكرر Shorts حتى تمرّر", s.shortsAutoAdvance) { e.set(K.shortsAutoAdvance, it) },
    PrefItem.Toggle("Shorts بملء الشاشة", "يختفي شريط التنقل وأشرطة النظام أثناء مشاهدة Shorts؛ ارجع للخروج", "يبقى شريط التنقل أسفل Shorts", s.shortsFullscreen) { e.set(K.shortsFullscreen, it) },
    PrefItem.Toggle("فتح Shorts في المشغّل العادي", "تفتح Shorts كفيديوهات عادية، مع شريط التقديم والإعدادات", "تفتح Shorts في مشغّل Shorts العمودي", s.shortsInRegularPlayer) { e.set(K.shortsInRegularPlayer, it) },
    PrefItem.Toggle("عدم الإعجاب في Shorts", "تظهر أعداد عدم الإعجاب من Return YouTube Dislike في Shorts", "لا تُظهر Shorts عدد عدم الإعجاب", s.rydShorts, enabled = s.rydEnabled) { e.set(K.rydShorts, it) },
    PrefItem.Toggle("إخفاء Shorts", "Shorts مخفية من الخلاصات والبحث", "تظهر Shorts", s.hideShorts) { e.set(K.hideShorts, it) },
)

private fun sponsorBlockItems(s: AppSettings, e: SettingsEnv): List<PrefItem> {
    val actions = SegmentAction.entries
    val mins = listOf(0f, 1f, 2f, 3f, 5f, 10f)
    val items = mutableListOf<PrefItem>(
        PrefItem.Toggle("تفعيل SponsorBlock", "تُتخطّى المقاطع أو تظهر حسب اختيارك أدناه", "SponsorBlock متوقف", s.sbEnabled) { e.set(K.sbEnabled, it) },
        PrefItem.Custom("حول SponsorBlock", "crowdsourced") {
            Text(
                "SponsorBlock قاعدة بيانات جماعية لمقاطع الرعاية والمقدمات وأجزاء أخرى من الفيديوهات قد ترغب في تخطيها. يتم البحث عن الفيديوهات ببادئة تجزئة قصيرة، لذا لا يعرف الخادم أبداً ما تشاهده.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        },
        PrefItem.Group("المقاطع"),
    )
    SbCategory.entries.forEach { cat ->
        items += PrefItem.Choice(
            cat.label, actions.map { it.label }, actions.indexOf(s.sbAction(cat)),
            summary = s.sbAction(cat).label, description = cat.description, enabled = s.sbEnabled,
            leading = Color(cat.color),
        ) { e.scope.launch { e.c.settings.setSbAction(cat, actions[it]) } }
    }
    items += listOf(
        PrefItem.Group("السلوك"),
        PrefItem.Toggle("إظهار إشعارات التخطي", "تظهر رسالة مع زر تراجع بعد التخطي", "تُتخطّى المقاطع بصمت", s.sbShowToast, enabled = s.sbEnabled) { e.set(K.sbShowToast, it) },
        PrefItem.Choice("الحد الأدنى لمدة المقطع", mins.map { if (it == 0f) "بدون حد أدنى" else "${it.toInt()} ثانية" }, mins.indexOf(s.sbMinDuration).coerceAtLeast(0), description = "يتم تجاهل المقاطع الأقصر.", enabled = s.sbEnabled) { e.set(K.sbMinDuration, mins[it]) },
        PrefItem.Group("مساهماتك"),
        PrefItem.Custom("إحصائيات SponsorBlock الخاصة بك", "stats time saved") { SponsorBlockStats(s, e) },
        PrefItem.Action("معرّف المستخدم الخاص", "انقر للنسخ. حافظ على سريته: فهو يتيح لأي شخص الإرسال باسمك.", Icons.Outlined.ContentCopy) { e.copy("المعرّف الخاص", s.sbUserId) },
        PrefItem.Input("تغيير معرّف المستخدم الخاص", "", "الصق معرّفاً من جهاز آخر للاحتفاظ بإحصائياتك", "30 حرفاً على الأقل") { v ->
            if (v.length >= 30) e.set(K.sbUserId, v) else e.actions.toast("المعرّف الخاص يتكوّن من 30 حرفاً على الأقل")
        },
        PrefItem.Action("إنشاء معرّف جديد", "يبدأ إحصائيات جديدة", Icons.Outlined.Refresh, confirm = "سيتم استبدال معرّفك الحالي. انسخه أولاً إذا أردت الاحتفاظ بإحصائياتك.") {
            e.set(K.sbUserId, SponsorBlock.newUserId()); e.actions.toast("تم إنشاء معرّف SponsorBlock جديد")
        },
        PrefItem.Input("الخادم", s.sbServer, s.sbServer, "https://sponsor.ajay.app") { v -> e.set(K.sbServer, v.ifBlank { AppSettings().sbServer }.trimEnd('/')) },
    )
    return items
}

private fun rydItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Toggle("إظهار عدم الإعجاب", "تظهر أعداد عدم الإعجاب بجانب زر عدم الإعجاب", "أعداد عدم الإعجاب مخفية", s.rydEnabled) { e.set(K.rydEnabled, it) },
    PrefItem.Toggle("العرض كنسبة مئوية", "يظهر عدم الإعجاب كنسبة مئوية من الأصوات", "يظهر عدم الإعجاب كرقم", s.rydPercentage, enabled = s.rydEnabled) { e.set(K.rydPercentage, it) },
    PrefItem.Toggle("عدم الإعجاب في Shorts", "تُظهر Shorts أعداد عدم الإعجاب", "لا تُظهر Shorts عدد عدم الإعجاب", s.rydShorts, enabled = s.rydEnabled) { e.set(K.rydShorts, it) },
    PrefItem.Custom("حول", "returnyoutubedislike.com") {
        Text(
            "تأتي أعداد عدم الإعجاب من returnyoutubedislikeapi.com. وهي تقديرية من بيانات مؤرشفة وأصوات مستخدمي الإضافة، لذا ليست دقيقة تماماً.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
    },
)

private fun deArrowItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Toggle("عناوين DeArrow", "تُستبدل عناوين جذب النقرات بعناوين من المجتمع", "عناوين الفيديو الأصلية", s.daTitles) { e.set(K.daTitles, it) },
    PrefItem.Toggle("صور مصغّرة DeArrow", "تُستبدل الصور المصغّرة بإطار من الفيديو", "الصور المصغّرة الأصلية", s.daThumbnails) { e.set(K.daThumbnails, it) },
    PrefItem.Group("الخوادم"),
    PrefItem.Input("خادم API", s.daServer, s.daServer, "https://sponsor.ajay.app") { e.set(K.daServer, it.ifBlank { AppSettings().daServer }.trimEnd('/')) },
    PrefItem.Input("خادم الصور المصغّرة", s.daThumbServer, s.daThumbServer, "https://dearrow-thumb.ajay.app") { e.set(K.daThumbServer, it.ifBlank { AppSettings().daThumbServer }.trimEnd('/')) },
)

private fun downloadItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Choice("الجودة الافتراضية", DL_QUALITIES.map { it.second }, qualityIndex(DL_QUALITIES, s.dlQuality), description = "يتم تنزيل الفيديو والصوت بشكل منفصل ودمجهما في ملف MP4 واحد.") { e.set(K.dlQuality, DL_QUALITIES[it].first) },
    PrefItem.Toggle("الصوت فقط افتراضياً", "التنزيلات تحفظ الصوت فقط (M4A)", "التنزيلات تحفظ الفيديو مع الصوت", s.dlAudioOnly) { e.set(K.dlAudioOnly, it) },
    PrefItem.Toggle("التنزيل عبر Wi-Fi فقط", "تنتظر التنزيلات شبكة غير محدودة", "التنزيلات تستخدم أي شبكة", s.dlWifiOnly) { e.set(K.dlWifiOnly, it) },
    PrefItem.Toggle(
        "الحفظ في مجلد التنزيلات", "تذهب الملفات إلى Download/أنير تيوب، وتظهر للتطبيقات الأخرى", "تبقى الملفات خاصة بـ أنير تيوب",
        s.dlPublicFolder, enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
    ) { e.set(K.dlPublicFolder, it) },
    PrefItem.Action("فتح التنزيلات", null, Icons.AutoMirrored.Outlined.ArrowForward) { e.actions.openDownloads() },
)

private fun privacyItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Group("سجلّ المشاهدة"),
    PrefItem.Toggle("حفظ سجلّ المشاهدة", "يُحفظ على هذا الجهاز، وفي سجلّ يوتيوب عند تسجيل الدخول برمز التلفزيون", "سجلّ المشاهدة متوقف مؤقتاً", s.saveWatchHistory) { e.set(K.saveWatchHistory, it) },
    PrefItem.Action("مسح سجلّ المشاهدة", "يزيل كل فيديو شاهدته وموضع الاستئناف", Icons.Outlined.DeleteOutline, destructive = true, confirm = "سيتم حذف سجلّ المشاهدة بالكامل. لا يمكن التراجع عن هذا.") {
        e.scope.launch { e.c.library.clearHistory(); e.actions.toast("تم مسح سجلّ المشاهدة") }
    },
    PrefItem.Group("سجلّ البحث"),
    PrefItem.Toggle("حفظ سجلّ البحث", "تُقترح عمليات البحث مجدداً لاحقاً", "لا يتم حفظ عمليات البحث", s.saveSearchHistory) { e.set(K.saveSearchHistory, it) },
    PrefItem.Action("مسح سجلّ البحث", null, Icons.Outlined.DeleteOutline, destructive = true, confirm = "سيتم حذف كل عمليات البحث المحفوظة.") {
        e.scope.launch { e.c.library.clearSearches(); e.actions.toast("تم مسح سجلّ البحث") }
    },
    PrefItem.Custom("الخصوصية", "account google") {
        Text(
            "ليس لدى أنير تيوب حساب. كل شيء (الاشتراكات والسجلّ وقوائم التشغيل) يبقى على هذا الجهاز. تُجلب صفحات الفيديو مباشرة من يوتيوب؛ ويستخدم SponsorBlock وDeArrow بادئات تجزئة حتى لا يعرفا ما تشاهده.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
    },
)

private fun backupItems(e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Group("استيراد"),
    PrefItem.Action("استيراد الاشتراكات", "Google Takeout CSV أو NewPipe JSON أو FreeTube أو OPML أو نسخة احتياطية من أنير تيوب", Icons.Outlined.FileDownload) { e.pickImport() },
    PrefItem.Action("استعادة نسخة احتياطية كاملة", "الاشتراكات والسجلّ وقوائم التشغيل والإعدادات", Icons.Outlined.RestartAlt) { e.pickRestore() },
    PrefItem.Group("تصدير"),
    PrefItem.Action("تصدير الاشتراكات (NewPipe JSON)", "يعمل مع NewPipe وLibreTube وTubular وغيرها", Icons.Outlined.FileUpload) { e.export(ExportKind.NewPipe) },
    PrefItem.Action("تصدير الاشتراكات (OPML)", "لقارئات RSS", Icons.Outlined.FileUpload) { e.export(ExportKind.Opml) },
    PrefItem.Action("تصدير الاشتراكات (YouTube CSV)", "تنسيق Google Takeout", Icons.Outlined.FileUpload) { e.export(ExportKind.Takeout) },
    PrefItem.Action("تصدير نسخة احتياطية كاملة", "كل ما يخزّنه أنير تيوب، في ملف واحد", Icons.Outlined.FileUpload) { e.export(ExportKind.Full) },
)

private fun networkItems(s: AppSettings, e: SettingsEnv): List<PrefItem> {
    val types = listOf("none" to "بدون وكيل", "http" to "HTTP", "socks" to "SOCKS5")
    return listOf(
        PrefItem.Toggle("استخدام IPv4 فقط", "تستخدم الطلبات الجديدة IPv4. أوقف هذا إذا حظر يوتيوب عنوان IPv4 الخاص بك", "يُستخدم IPv4 وIPv6", s.ipv4Only) { e.set(K.ipv4Only, it) },
        PrefItem.Group("الوكيل"),
        PrefItem.Choice("نوع الوكيل", types.map { it.second }, idx(types, s.proxyType)) { e.set(K.proxyType, types[it].first) },
        PrefItem.Input("المضيف", s.proxyHost, s.proxyHost.ifBlank { "غير مضبوط" }, "127.0.0.1", enabled = s.proxyType != "none") { e.set(K.proxyHost, it) },
        PrefItem.Input("المنفذ", if (s.proxyPort > 0) s.proxyPort.toString() else "", if (s.proxyPort > 0) s.proxyPort.toString() else "غير مضبوط", "8080", numeric = true, enabled = s.proxyType != "none") {
            e.set(K.proxyPort, it.toIntOrNull()?.coerceIn(0, 65535) ?: 0)
        },
    )
}

private fun aboutItems(s: AppSettings, e: SettingsEnv): List<PrefItem> = listOf(
    PrefItem.Custom("أنير تيوب", "version") { AboutHeader() },
    PrefItem.Group("بُني باستخدام"),
    PrefItem.Action("NewPipe Extractor", "يقرأ يوتيوب بدون API الرسمية (GPLv3)") { e.actions.openUrl("https://github.com/TeamNewPipe/NewPipeExtractor") },
    PrefItem.Action("SponsorBlock", "sponsor.ajay.app") { e.actions.openUrl("https://sponsor.ajay.app") },
    PrefItem.Action("Return YouTube Dislike", "returnyoutubedislike.com") { e.actions.openUrl("https://returnyoutubedislike.com") },
    PrefItem.Action("DeArrow", "dearrow.ajay.app") { e.actions.openUrl("https://dearrow.ajay.app") },
    PrefItem.Action("Jetpack Compose, Media3 (ExoPlayer), Room, Coil, OkHttp", "Apache License 2.0") {},
    PrefItem.Group("إعادة تعيين"),
    PrefItem.Action("إعادة تعيين كل الإعدادات", "تبقى الاشتراكات والسجلّ وقوائم التشغيل", Icons.Outlined.RestartAlt, destructive = true, confirm = "يعود كل إعداد إلى قيمته الافتراضية. وتبقى اشتراكاتك وسجلّك وقوائم التشغيل كما هي.") {
        e.scope.launch {
            val id = e.c.settings.current.sbUserId
            e.c.settings.resetAll()
            e.c.settings.set(K.sbUserId, id)
            e.actions.toast("تمت إعادة تعيين الإعدادات")
        }
    },
)

// ------------------------------------------------------------------ custom rows

@Composable
private fun AboutHeader() {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AppLogo()
        Spacer(Modifier.height(10.dp))
        Text("الإصدار ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text("عميل يوتيوب خاص. بدون إعلانات، بدون حساب، بدون تتبّع.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun UpdateStatusRow(e: SettingsEnv) {
    val state by e.c.updater.state.collectAsState()
    UpdateStatusRow(state, onCheck = { e.c.updater.checkForUpdate(manual = true) }, onUpdate = { e.c.updater.openDialog() })
}

@Composable
internal fun UpdateStatusRow(state: com.streamtube.app.data.update.UpdateState, onCheck: () -> Unit, onUpdate: () -> Unit) {
    val idleText = "التحقق من إصدارات GitHub بحثاً عن APK أحدث"
    val currentText = "لديك أحدث إصدار (${BuildConfig.VERSION_NAME})"
    val subtitle = when (val st = state) {
        com.streamtube.app.data.update.UpdateState.Idle -> idleText
        com.streamtube.app.data.update.UpdateState.Checking -> "جارٍ التحقق…"
        com.streamtube.app.data.update.UpdateState.UpToDate -> currentText
        is com.streamtube.app.data.update.UpdateState.Available -> "يتوفر الإصدار ${st.release.version}"
        is com.streamtube.app.data.update.UpdateState.Downloading -> "جارٍ التنزيل… ${(st.progress * 100).toInt()}%"
        is com.streamtube.app.data.update.UpdateState.ReadyToInstall -> "الإصدار ${st.release.version} جاهز للتثبيت"
        is com.streamtube.app.data.update.UpdateState.Error -> st.message
    }
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val padding = ButtonDefaults.TextButtonContentPadding
    val slotWidth = with(LocalDensity.current) {
        maxOf(measurer.measure("تحقق", labelStyle).size.width, measurer.measure("تحديث", labelStyle).size.width).toDp()
    } + padding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + padding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
    val actionSlot = Modifier.width(maxOf(ButtonDefaults.MinWidth, slotWidth))
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("التحديثات", style = MaterialTheme.typography.bodyLarge)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val style = MaterialTheme.typography.bodyMedium
                // Reserve only the lines the resting status needs at this width and font scale.
                val lines = maxOf(
                    measurer.measure(idleText, style, constraints = constraints).lineCount,
                    measurer.measure(currentText, style, constraints = constraints).lineCount,
                )
                Text(subtitle, minLines = lines, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        when (val st = state) {
            is com.streamtube.app.data.update.UpdateState.Available,
            is com.streamtube.app.data.update.UpdateState.ReadyToInstall -> {
                TextButton(onClick = onUpdate, modifier = actionSlot) { Text("تحديث") }
            }
            com.streamtube.app.data.update.UpdateState.Checking,
            is com.streamtube.app.data.update.UpdateState.Downloading -> {
                Box(actionSlot.height(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }
            else -> {
                TextButton(onClick = onCheck, modifier = actionSlot) { Text("تحقق") }
            }
        }
    }
}

@Composable
private fun CaptionPreview(s: AppSettings) {
    Box(
        Modifier.padding(horizontal = 20.dp, vertical = 8.dp).fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF3A4A5A), Color(0xFF1B2530)))),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Text(
            "تبدو التسميات التوضيحية هكذا",
            color = Color.White,
            fontSize = MaterialTheme.typography.bodyLarge.fontSize * s.captionScale,
            style = if (s.captionBackground) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyLarge.copy(
                shadow = androidx.compose.ui.graphics.Shadow(Color.Black, blurRadius = 6f),
            ),
            modifier = Modifier.padding(bottom = 14.dp)
                .then(if (s.captionBackground) Modifier.background(Color.Black.copy(alpha = 0.75f)).padding(horizontal = 6.dp, vertical = 2.dp) else Modifier),
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun BlockedKeywords(s: AppSettings, e: SettingsEnv) {
    var text by rememberSaveable { mutableStateOf("") }
    fun add() {
        val k = text.trim()
        if (k.isNotEmpty()) e.set(K.blockedKeywords, s.blockedKeywords + k)
        text = ""
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text("الكلمات المفتاحية المحظورة", style = MaterialTheme.typography.bodyLarge)
        Text("تُخفى الفيديوهات التي يحتوي عنوانها أو قناتها على إحدى هذه الكلمات.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            text, { text = it }, singleLine = true, placeholder = { Text("أضف كلمة مفتاحية") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { add() }),
            trailingIcon = { TextButton(onClick = { add() }, enabled = text.isNotBlank()) { Text("إضافة") } },
            modifier = Modifier.fillMaxWidth(),
        )
        if (s.blockedKeywords.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            s.blockedKeywords.sorted().forEach { k ->
                InputChip(
                    selected = false, onClick = { e.set(K.blockedKeywords, s.blockedKeywords - k) }, label = { Text(k) },
                    trailingIcon = { Icon(Icons.Outlined.Close, "إزالة $k", Modifier.size(16.dp)) },
                )
            }
        }
    }
}

@Composable
private fun BlockedChannels(e: SettingsEnv) {
    val blocked by e.c.library.blocked.collectAsState(emptyList())
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text("القنوات المحظورة", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 20.dp))
        Text(
            if (blocked.isEmpty()) "احظر القنوات من قائمة الفيديو أو من صفحة القناة." else "فيديوهاتهم مخفية في كل مكان.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp),
        )
        blocked.forEach { b ->
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(b.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).clickable { e.actions.openChannel(b.url, b.name) }.padding(vertical = 12.dp))
                TextButton(onClick = { e.scope.launch { e.c.library.unblock(b.url) } }) { Text("إلغاء الحظر") }
            }
        }
    }
}

@Composable
private fun SponsorBlockStats(s: AppSettings, e: SettingsEnv) {
    var reload by remember { mutableIntStateOf(0) }
    val stats by produceState<Result<com.streamtube.app.data.services.SbUserInfo>?>(null, s.sbUserId, s.sbServer, reload) {
        value = null
        value = runCatching { e.c.sponsorBlock.userInfo(s.sbServer, s.sbUserId) }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        val r = stats
        when {
            s.sbUserId.isBlank() -> Text("لا يوجد معرّف بعد.", style = MaterialTheme.typography.bodyMedium)
            r == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(10.dp))
                Text("جارٍ تحميل إحصائياتك…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            r.isFailure -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text("تعذّر تحميل الإحصائيات", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { reload++ }) { Text("إعادة المحاولة") }
            }
            else -> {
                val u = r.getOrThrow()
                if (u.segmentCount == 0) Text("لا توجد مساهمات بعد لهذا المعرّف. ستُحتسب المقاطع التي ترسلها هنا.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("المقاطع", u.segmentCount.toString(), Modifier.weight(1f))
                    StatTile("عمليات تخطي الآخرين", Format.compact(u.viewCount), Modifier.weight(1f))
                    StatTile("الوقت الموفَّر", "${(u.minutesSaved / 60).let { if (it >= 1) "%.1f ساعة".format(it) else "${u.minutesSaved.toInt()} دقيقة" }}", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(StreamTubeTheme.extra.chip).padding(12.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------------------------------------------------------------- the screen

@Composable
fun SettingsScreen(category: String?) {
    val c = LocalContainer.current
    val actions = LocalActions.current
    val s = LocalSettings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingExport by remember { mutableStateOf<ExportKind?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = "جارٍ الاستيراد…"
            val msg = runCatching { importSubscriptions(c, context, uri) }.getOrElse { "فشل الاستيراد: ${it.message ?: it::class.java.simpleName}" }
            busy = null
            actions.toast(msg)
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = "جارٍ الاستعادة…"
            val msg = runCatching {
                val text = readText(context, uri)
                if (SubscriptionFormats.detect(text) != SubscriptionFormats.Format.StreamTube) error("هذه ليست نسخة احتياطية من أنير تيوب")
                val r = FullBackup.restore(text, c.db, c.settings)
                "تمت استعادة ${r.subscriptions} اشتراك جديد و${r.history} إدخال في السجلّ و${r.playlists} قائمة تشغيل"
            }.getOrElse { "فشلت الاستعادة: ${it.message ?: it::class.java.simpleName}" }
            busy = null
            actions.toast(msg)
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val kind = pendingExport
        pendingExport = null
        if (uri != null && kind != null) scope.launch {
            busy = "جارٍ التصدير…"
            val msg = runCatching {
                val subs = c.db.subscriptions().list()
                val text = when (kind) {
                    ExportKind.NewPipe -> SubscriptionFormats.toNewPipe(subs)
                    ExportKind.Opml -> SubscriptionFormats.toOpml(subs)
                    ExportKind.Takeout -> SubscriptionFormats.toTakeoutCsv(subs)
                    ExportKind.Full -> FullBackup.export(c.db, c.settings)
                }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
                }
                if (kind == ExportKind.Full) "تم حفظ النسخة الاحتياطية" else "تم تصدير ${subs.size} اشتراك"
            }.getOrElse { "فشل التصدير: ${it.message ?: it::class.java.simpleName}" }
            busy = null
            actions.toast(msg)
        }
    }
    val env = SettingsEnv(
        c, actions, scope, context,
        pickImport = { importLauncher.launch(arrayOf("*/*")) },
        pickRestore = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
        export = { kind -> pendingExport = kind; exportLauncher.launch(kind.fileName) },
    )

    val categories = settingsCategories(context)
    val cat = categories.firstOrNull { it.key == category }
    Column(Modifier.fillMaxSize()) {
        if (cat == null) RootSettings(s, env, categories) else {
            BackTopBar(cat.title)
            Box(Modifier.fillMaxSize()) {
                PrefList(categoryItems(cat.key, s, env), Modifier.fillMaxSize())
                busy?.let { BusyBanner(it, Modifier.align(Alignment.BottomCenter)) }
            }
        }
    }
}

@Composable
private fun BusyBanner(text: String, modifier: Modifier) {
    Row(
        modifier.padding(16.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.inverseSurface).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.inverseOnSurface)
        Spacer(Modifier.width(12.dp))
        Text(text, color = MaterialTheme.colorScheme.inverseOnSurface)
    }
}

@Composable
private fun RootSettings(s: AppSettings, env: SettingsEnv, categories: List<SettingsCategory>) {
    var query by rememberSaveable { mutableStateOf("") }
    BackTopBar(stringResource(R.string.settings_title))
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) Text(stringResource(R.string.settings_search), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
            BasicTextField(
                query, { query = it }, singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) IconButton(onClick = { query = "" }, modifier = Modifier.size(24.dp)) { Icon(Icons.Outlined.Close, stringResource(R.string.settings_clear)) }
    }
    AnimatedContent(query.isBlank(), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "settingsSearch") { browsing ->
        if (browsing) LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(categories, key = { it.key }) { cat ->
                BaseRow(cat.title, cat.summary, onClick = { env.actions.openSettings(cat.key) }, leading = {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                        Icon(cat.icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
                    }
                })
            }
        } else {
            val words = query.trim().lowercase().split(' ').filter { it.isNotBlank() }
            val index = remember(categories, s, env) {
                categories.map { it to categoryItems(it.key, s, env) }
            }
            val results = index.flatMap { (cat, items) ->
                items.filter { it !is PrefItem.Group && words.all { w -> it.search.lowercase().contains(w) || cat.title.lowercase().contains(w) } }.map { cat to it }
            }
            if (results.isEmpty()) StateMessage(Icons.Outlined.Tune, stringResource(R.string.settings_empty))
            else LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                var last: SettingsCategory? = null
                results.forEachIndexed { i, (cat, item) ->
                    if (cat != last) {
                        last = cat
                        item(key = "h:${cat.key}") {
                            Text(cat.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 4.dp))
                        }
                    }
                    item(key = "r:$i:${item.title}") { PrefRow(item) }
                }
            }
        }
    }
}

/** The account row at the top of Settings, like ReVanced's account entry. */
@Composable
private fun AccountEntry(env: SettingsEnv) {
    val account by env.c.account.account.collectAsState(null)
    BaseRow(
        account?.name ?: stringResource(R.string.settings_sign_in),
        account?.let { listOfNotNull(it.handle, stringResource(R.string.settings_account_signed_in)).joinToString(" · ") } ?: stringResource(R.string.settings_account_signed_out),
        onClick = { env.actions.openAccount() },
        leading = {
            if (account?.avatar != null) com.streamtube.app.ui.components.Avatar(account?.avatar, 40.dp)
            else Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.AccountCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
        },
    )
}

private suspend fun readText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    context.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
}

/** Imports subscriptions from any supported file; a full backup restores just its subscriptions. */
suspend fun importSubscriptions(c: AppContainer, context: Context, uri: Uri): String {
    val text = readText(context, uri)
    val format = SubscriptionFormats.detect(text) ?: error("ملف غير معروف")
    val subs = withContext(Dispatchers.Default) { SubscriptionFormats.parse(text, format) }
    if (subs.isEmpty()) return "لم يتم العثور على قنوات يوتيوب في ملف ${format.label} هذا"
    val added = c.library.importSubscriptions(subs)
    if (added > 0) c.scope.launch { runCatching { c.feed.refresh() } }
    return "تم استيراد $added قناة جديدة من أصل ${subs.size} من ${format.label}"
}


private val SPEEDS = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f)
private val HOLD_SPEEDS = listOf(1.5f, 2f, 2.5f, 3f, 4f)
private val CAPTION_SIZES = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)

/** A choice between fixed numbers; a stored value between two steps selects the nearest. */
private fun floatChoice(
    title: String,
    values: List<Float>,
    current: Float,
    label: (Float) -> String,
    enabled: Boolean = true,
    set: (Float) -> Unit,
) = PrefItem.Choice(
    title, values.map(label), values.indices.minBy { kotlin.math.abs(values[it] - current) }, enabled = enabled,
) { set(values[it]) }
