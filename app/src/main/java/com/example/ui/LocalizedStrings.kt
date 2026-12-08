package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.model.AppLanguage

@Immutable
data class UiStrings(
    val statusConnected: String,
    val statusConnecting: String,
    val statusDisconnected: String,
    val lampLabel: (Int) -> String,
    val relayLabel: (Int) -> String,
    val activeCountLabel: (Int) -> String,
    val lampOn: String,
    val lampOff: String,
    val lampUnknown: String,
    val turnOffAll: String,
    val tapToConfigure: String,
    val settingsTitle: String,
    val settingsSubtitle: String,
    val ipLabel: String,
    val ipPlaceholder: String,
    val portLabel: String,
    val languageLabel: String,
    val languagePersian: String,
    val languageEnglish: String,
    val saveAndReconnect: String,
    val cancel: String,
    val openServerGuide: String,
    val guideTitle: String,
    val guideInstallTitle: String,
    val guideWiringTitle: String,
    val guideWiringNote: String,
    val guideSafetyTitle: String,
    val guideSafetyBody: String,
    val guideCodeTitle: String,
    val copy: String,
    val copied: String,
    val close: String,
    val colRelay: String,
    val colPhysical: String,
    val colBcm: String,
)

private val PersianStrings = UiStrings(
    statusConnected = "متصل به رزبری پای",
    statusConnecting = "در حال اتصال…",
    statusDisconnected = "قطع شده",
    lampLabel = { id -> "لامپ ${toPersianDigit(id)}" },
    relayLabel = { id -> "کانال ${toPersianDigit(id)}" },
    activeCountLabel = { count -> "${toPersianDigit(count)} روشن" },
    lampOn = "روشن",
    lampOff = "خاموش",
    lampUnknown = "—",
    turnOffAll = "خاموش کردن همه",
    tapToConfigure = "برای تنظیم IP لمس کنید",
    settingsTitle = "تنظیمات اتصال",
    settingsSubtitle = "آدرس IP رزبری پای در شبکه محلی را وارد کنید",
    ipLabel = "آدرس IP رزبری پای",
    ipPlaceholder = "192.168.1.100",
    portLabel = "پورت WebSocket",
    languageLabel = "زبان رابط کاربری",
    languagePersian = "فارسی (RTL)",
    languageEnglish = "English (LTR)",
    saveAndReconnect = "ذخیره و اتصال مجدد",
    cancel = "انصراف",
    openServerGuide = "راهنمای سرور رزبری پای و سیم‌کشی (server.py)",
    guideTitle = "راه‌اندازی رزبری پای ۳",
    guideInstallTitle = "۱. نصب پیش‌نیازها و اجرا",
    guideWiringTitle = "۲. سیم‌کشی ماژول رله ۴ کاناله (Active-Low)",
    guideWiringNote = "سیم فاز (برق ۲۲۰ ولت) هر لامپ را از ترمینال‌های COM و NO رله عبور دهید.",
    guideSafetyTitle = "هشدار ایمنی برق ۲۲۰ ولت",
    guideSafetyBody = "کار با برق شهری ۲۲۰ ولت می‌تواند باعث برق‌گرفتگی مرگبار یا آتش‌سوزی شود. پیش از هرگونه سیم‌کشی، فیوز اصلی را قطع کرده و با فازمتر از نبود برق مطمئن شوید. فقط سیم فاز را از رله عبور دهید، از رله با عایق اپتوکوپلر (۱۰A / 250V) استفاده کنید و برد رله را در جعبه عایق قرار دهید. در صورت نداشتن مهارت کافی، از برق‌کار مجاز کمک بگیرید.",
    guideCodeTitle = "۳. کد کامل server.py",
    copy = "کپی",
    copied = "کپی شد",
    close = "بستن",
    colRelay = "رله",
    colPhysical = "پایه فیزیکی",
    colBcm = "GPIO (BCM)",
)

private val EnglishStrings = UiStrings(
    statusConnected = "Connected to Raspberry Pi",
    statusConnecting = "Connecting…",
    statusDisconnected = "Disconnected",
    lampLabel = { id -> "Lamp $id" },
    relayLabel = { id -> "Channel $id" },
    activeCountLabel = { count -> "$count on" },
    lampOn = "On",
    lampOff = "Off",
    lampUnknown = "—",
    turnOffAll = "Turn off all",
    tapToConfigure = "Tap to configure IP",
    settingsTitle = "Connection Settings",
    settingsSubtitle = "Enter your Raspberry Pi's local network IP address",
    ipLabel = "Raspberry Pi IP Address",
    ipPlaceholder = "192.168.1.100",
    portLabel = "WebSocket Port",
    languageLabel = "Interface Language",
    languagePersian = "فارسی (RTL)",
    languageEnglish = "English (LTR)",
    saveAndReconnect = "Save & Reconnect",
    cancel = "Cancel",
    openServerGuide = "Raspberry Pi server & wiring guide (server.py)",
    guideTitle = "Raspberry Pi 3 Setup",
    guideInstallTitle = "1. Install & Run",
    guideWiringTitle = "2. 4-Channel Relay Wiring (Active-Low)",
    guideWiringNote = "Wire each lamp's live (phase) conductor through the relay's COM and NO terminals.",
    guideSafetyTitle = "220V Mains Electricity Warning",
    guideSafetyBody = "Working with 220V AC mains electricity can cause fatal electric shock or fire. Always turn off the circuit breaker and verify with a voltage tester before touching wiring. Switch only the live (phase) wire, use an opto-isolated relay rated for at least 10A / 250V AC, and house the module inside an insulated enclosure. Hire a licensed electrician if unsure.",
    guideCodeTitle = "3. Complete server.py",
    copy = "Copy",
    copied = "Copied",
    close = "Close",
    colRelay = "Relay",
    colPhysical = "Physical Pin",
    colBcm = "GPIO (BCM)",
)

fun stringsFor(language: AppLanguage): UiStrings = when (language) {
    AppLanguage.PERSIAN -> PersianStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

private fun toPersianDigit(number: Int): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return number.toString().map { ch ->
        if (ch in '0'..'9') persianDigits[ch - '0'] else ch
    }.joinToString("")
}
