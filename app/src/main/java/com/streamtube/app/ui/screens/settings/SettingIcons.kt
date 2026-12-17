package com.streamtube.app.ui.screens.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material.icons.outlined.Preview
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwipeDown
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnLock
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.streamtube.app.ui.icons.AppIcons

/**
 * Every setting gets an icon, as in ReVanced's settings. The first rule whose words appear in the
 * title wins, so specific rules come before general ones.
 */
private val RULES: List<Pair<List<String>, () -> ImageVector>> = listOf(
    listOf("عدم الإعجاب في") to { Icons.Outlined.ThumbDown },
    listOf("الخادم", "المضيف") to { Icons.Outlined.Dns },
    listOf("سوداء نقية") to { Icons.Outlined.Contrast },
    listOf("material you") to { Icons.Outlined.Wallpaper },
    listOf("السمة") to { Icons.Outlined.DarkMode },
    listOf("مستديرة") to { Icons.Outlined.RoundedCorner },
    listOf("صفحة البدء") to { Icons.Outlined.Home },
    listOf("الشبكة") to { Icons.Outlined.GridView },
    listOf("شريط التنقل") to { Icons.AutoMirrored.Outlined.Label },
    listOf("حجم التسميات") to { Icons.Outlined.FormatSize },
    listOf("التسميات", "التسميات") to { Icons.Outlined.ClosedCaption },
    listOf("اللغة") to { Icons.Outlined.Translate },
    listOf("المنطقة") to { Icons.Outlined.Public },
    listOf("خلاصة الصفحة") to { Icons.Outlined.DynamicFeed },
    listOf("الاستكشاف") to { Icons.Outlined.Explore },
    listOf("shorts") to { AppIcons.ShortsOutlined },
    listOf("المباشر") to { Icons.Outlined.LiveTv },
    listOf("القادمة") to { Icons.Outlined.Schedule },
    listOf("شاهدتها") to { Icons.Outlined.VisibilityOff },
    listOf("صور القنوات") to { Icons.Outlined.AccountCircle },
    listOf("المشاهدات") to { Icons.Outlined.Visibility },
    listOf("المشتركين") to { Icons.Outlined.Group },
    listOf("التعليقات") to { Icons.AutoMirrored.Outlined.Comment },
    listOf("ذات الصلة") to { Icons.Outlined.VideoLibrary },
    listOf("الوصف") to { Icons.Outlined.Description },
    listOf("الفصول") to { Icons.Outlined.Bookmarks },
    listOf("معاينة شريط", "صور مصغّرة dearrow", "الصور المصغّرة") to { Icons.Outlined.Image },
    listOf("عناوين dearrow", "العنوان") to { Icons.Outlined.Title },
    listOf("الترميز") to { Icons.Outlined.Memory },
    listOf("المطوّل") to { Icons.Outlined.FastForward },
    listOf("السرعة") to { Icons.Outlined.Speed },
    listOf("الصوت فقط", "الخلفية") to { Icons.Outlined.Headphones },
    listOf("الصوت الأصلي") to { Icons.Outlined.RecordVoiceOver },
    listOf("wi-fi فقط") to { Icons.Outlined.Wifi },
    listOf("الجودة") to { Icons.Outlined.HighQuality },
    listOf("التشغيل التلقائي", "تشغيل التالي") to { Icons.Outlined.SkipNext },
    listOf("صورة داخل صورة") to { Icons.Outlined.PictureInPicture },
    listOf("الاستئناف") to { Icons.Outlined.Restore },
    listOf("تكرار") to { Icons.Outlined.Repeat },
    listOf("التدوير") to { Icons.Outlined.ScreenRotation },
    listOf("إخفاء عناصر التحكم", "الحد الأدنى لمدة المقطع") to { Icons.Outlined.Timer },
    listOf("النقر المزدوج") to { Icons.Outlined.TouchApp },
    listOf("السطوع") to { Icons.Outlined.BrightnessMedium },
    listOf("مستوى الصوت") to { Icons.AutoMirrored.Outlined.VolumeUp },
    listOf("التمرير لأسفل") to { Icons.Outlined.SwipeDown },
    listOf("نسبة مئوية") to { Icons.Outlined.Percent },
    listOf("عدم الإعجاب") to { Icons.Outlined.ThumbDown },
    listOf("إشعارات") to { Icons.Outlined.Notifications },
    listOf("إنشاء معرّف") to { Icons.Outlined.Refresh },
    listOf("معرّف المستخدم") to { Icons.Outlined.Key },
    listOf("إحصائيات") to { Icons.Outlined.BarChart },
    listOf("تفعيل sponsorblock") to { Icons.Outlined.Block },
    listOf("المنفذ") to { Icons.Outlined.SettingsEthernet },
    listOf("الوكيل") to { Icons.Outlined.VpnLock },
    listOf("ipv4") to { Icons.Outlined.Lan },
    listOf("فتح التنزيلات") to { Icons.Outlined.FolderOpen },
    listOf("مسح") to { Icons.Outlined.DeleteSweep },
    listOf("سجلّ البحث") to { Icons.Outlined.Search },
    listOf("سجلّ المشاهدة") to { Icons.Outlined.History },
    listOf("استعادة") to { Icons.Outlined.Restore },
    listOf("نسخة احتياطية كاملة") to { Icons.Outlined.Backup },
    listOf("تصدير") to { Icons.Outlined.FileUpload },
    listOf("استيراد") to { Icons.Outlined.FileDownload },
    listOf("إعادة تعيين") to { Icons.Outlined.RestartAlt },
    listOf("الخصوصية") to { Icons.Outlined.PrivacyTip },
    listOf("معاينة") to { Icons.Outlined.Preview },
    listOf("newpipe", "jetpack", "المكتبة", "المكتبات") to { Icons.Outlined.Code },
    listOf("حول", "stream tube", "الإصدار") to { Icons.Outlined.Info },
)

/** The icon for a settings row with this title. */
fun settingIcon(title: String): ImageVector {
    val t = title.lowercase()
    return RULES.firstOrNull { (words, _) -> words.any { it in t } }?.second?.invoke() ?: Icons.Outlined.Tune
}
