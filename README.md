# TabYou — Desktop-Grade Adaptive Browser (`v0.6.12`)

**[English](#tabyou--desktop-grade-adaptive-browser-v041) | [العربية](#arabic-section)**

> [!NOTE]
> **Adaptive Phone, Foldable & Tablet Support (`arm64-v8a` / Android 12+ / API 31+):** TabYou adapts live by window width with **zero features stripped**:
> - **Expanded (`≥ 600dp` — tablets & unfolded inner foldable screens):** Full desktop workspace (persistent vertical sidebar, top command bar, 2–4 pane split view).
> - **Compact (`< 600dp` — phones, folded cover screens, narrow split-screen):** Clean phone-browser layout with slide-over Tabs & Profiles drawer, responsive Settings & Start Page, mobile viewport scaling, inline `Back`/`Forward`/`Reload`/`Home`/`Settings` bar, and optional **Address Bar at Bottom** mode.

**TabYou** brings a desktop-grade workspace browser to Android tablets, foldables, and phones—powered by **Jetpack Compose** and **Mozilla GeckoView**.

## Install & Auto-Update

- **Obtainium (Recommended):**
  1. In Obtainium → **Add app** → paste `https://github.com/Mr-ALA/tabyou-android`
  2. Or import [`obtainium.json`](https://raw.githubusercontent.com/Mr-ALA/tabyou-android/main/obtainium.json) directly.
- **Direct Sideload APK (`v0.6.12`):** [`TabYou-v0.6.12.apk`](https://github.com/Mr-ALA/tabyou-android/releases/download/v0.6.12/TabYou-v0.6.12.apk)
- **GitHub Releases:** Download any release from [**Releases**](https://github.com/Mr-ALA/tabyou-android/releases/latest).
- **In-App Self-Updater:** Built into **Settings → Updates & About → Check for Updates** (with live download progress bar).

---

## Specifications & Feature Matrix

| Category | Capability | Since |
| :--- | :--- | :--- |
| **Platform** | Android 12+ (API 31+), `arm64-v8a`, Adaptive Phone / Foldable / Tablet (`< 600dp` & `≥ 600dp`), checkable **Desktop site** mode | `v0.3.9`–`v0.3.12` |
| **System Role** | Default Internet Browser (`ROLE_BROWSER`), Standalone Web App Windows (`WebAppActivity` with site favicons), Multi-Window (`SecondaryBrowserActivity`), Share Target (`ACTION_SEND`), Multi-Window Drag & Drop | `v0.2.0`–`v0.2.5` |
| **Multi-Profile Engine** | True separate users (`ProfileManager`): isolated GeckoView `contextId`, separate Bookmarks, History, Reading List, Speed Dial, Password Vault namespace, Userscripts, Theme/Settings, optional `BiometricPrompt` lock, and Edit/Confirm-Delete on long-press | `v0.3.0`, `v0.3.8` |
| **Themes & Palettes** | 17 paired **Light** & **Dark** themes (TabYou classics, 7 official **Chrome Material** palettes, 4 **Brave** palettes), **unified design tokens**, **phone `⋮` rounded bottom sheet**, **integrated address-bar loading hairline**, icon-driven empty states & sidebar `animateItem()` transitions | `v0.3.1`, `v0.5.1` |
| **Workspace & Split View** | Collapsible Vertical Tabs (Hidden or 56dp Icon Rail), Auto-Collapse, Instant Tab Search (`Filter tabs…`), Drag-and-Drop Reorder, **Collapsible Tree-Tab Branches** (`+N` badge), Tab Groups, Merged `SplitUnit` 2–4 Pane Grids (`Side-by-Side` & `Top / Bottom`) with **Export/Share Split Group**, **Named Session Templates**, **Compare Scroll Sync**, F11 Focus Mode, Quick-Peek, Burn Workspace (`🔥`) | `v0.2.1`, `v0.3.4`, `v0.3.6`, `v0.4.3` |
| **Passwords & 2FA Vault** | Hardware-backed Keystore **AES-256-GCM** vault, Auto-Prompt to Save & Auto-Detect Password Updates, optional **Biometric / Device PIN** lock, built-in **RFC 6238 TOTP (2FA)** generator (`otpauth://` / Base32) with 30s countdown & 1-tap copy, local **Password Health Audit** (weak/reused/2FA), Android System Autofill, Installed-Browser Import Wizard (`.html`/`.csv` with auto-delete) | `v0.2.4`, `v0.3.2` |
| **Privacy & Shields** | Mozilla GeckoView, Strict ETP, Live Tracker Badge, **URL Tracking Parameter Stripper**, **Per-Site Permissions Center** (Camera/Mic/Location/Notifications), optional **Cookie Banner Auto-Dismiss**, **Shield Network Inspector** (blocked request URLs), 1-tap **Visual Element Hider**, Per-Site Shields (Tracking/JS/Site Data), **Site Storage & Cookie Inspector**, 12 DoH Presets + Custom | `v0.2.3`, `v0.3.3`, `v0.4.2` |
| **Extensions & DevTools** | Firefox `.xpi` WebExtensions (`addons.mozilla.org` + per-session popups/options), 1-click **`.user.js` Userscript Installer**, Offline **Eruda** Console, Custom CSS/JS rules | `v0.1.13`, `v0.2.3` |
| **Media, Reading & Tools** | **Global Media Mini-Controller** (sidebar footer: Play/Pause, Mute, Cast/Share, Video Helper), Picture-in-Picture, Per-Tab Mute/Speaker badge, Playback Speed (`1.0x–2.0x`), Volume Boost (`100%–200%`), Reader Mode v2, **Offline Reading List**, **1-Tap Page Translation**, Save as PDF, **Full-Page Screenshot (scroll & stitch `.png`)**, Downloads Manager v2 with **Per-Profile Download Folders** (`FileProvider` tap-to-open & Retry) | `v0.2.2`, `v0.3.4`, `v0.3.5`, `v0.3.12`, `v0.4.4` |
| **Performance & Shortcuts** | Auto-Sleep Background Tabs + **Never Sleep Domains** allowlist, **Custom Search Bangs (`!bang`)**, **Omnibox Calculator & Unit Converter**, **Per-Site Zoom Badge**, **Keyboard Shortcut Customizer** (`Ctrl+<Key>`), Command Palette v2 (`Ctrl+K`) | `v0.2.1`, `v0.3.4`, `v0.3.6`, `v0.4.1` |
| **Native Managers** | Full-page responsive **Bookmarks** (`tabyou://bookmarks` + HTML export), **History** (`tabyou://history` grouped by date + range clear), and **Persistent Downloads** (`tabyou://downloads` with system notifications, deduplication, Clean Missing, filters, Open, Share, Retry, Delete) | `v0.4.0`, `v0.5.0` |
| **Backup & Sync v3** | **Argon2id + AES-256-GCM** encrypted `.tabyou.enc` SAF backup, HTTPS-enforced WebDAV / Git sync (`schema = 3`: Bookmarks, Userscripts, Speed Dial, Workspaces, Reading List, Profiles, Keystore logins & TOTP, **Session Templates**, **Per-Site Permissions**, and **Custom Bangs**), and **Scheduled Background Backup** (`WorkManager`) | `v0.2.4`, `v0.3.7`, `v0.4.5` |

---

## Build from Source

### Requirements
- JDK 17
- Android SDK (API 34) configured in `local.properties` or `ANDROID_HOME`

```sh
./gradlew testDebugUnitTest assembleDebug
```

## Documentation
- [`CHANGELOG.md`](CHANGELOG.md)
- [`architecture.md`](architecture.md)
- [`SECURITY.md`](SECURITY.md)

---

<a id="arabic-section"></a>

<div dir="rtl" align="right">

<h1 dir="rtl" align="right">TabYou — متصفح متكامل بمستوى سطح المكتب (<code>v0.6.12</code>)</h1>

<blockquote dir="rtl" align="right">
<p dir="rtl" align="right"><strong>متوافق تلقائياً مع الهواتف والأجهزة القابلة للطي والأجهزة اللوحية (<code>arm64-v8a</code> / Android 12+ / API 31+):</strong> يتكيف TabYou تلقائياً حسب عرض الشاشة <strong>بدون حذف أي ميزة</strong>:</p>
<ul dir="rtl" align="right">
  <li><strong>الشاشات الكبيرة (<code>≥ 600dp</code> — التابلت والشاشة الداخلية للأجهزة القابلة للطي):</strong> تجربة سطح مكتب كاملة (شريط جانبي ثابت، شريط أوامر علوي، وتقسيم شاشة حتى 4 نوافذ).</li>
  <li><strong>الشاشات الصغيرة (<code>&lt; 600dp</code> — الهواتف والشاشة الخارجية للأجهزة القابلة للطي):</strong> واجهة هاتف مريحة مع قائمة جانبية منزلقة للتبويبات والملفات الشخصية، صفحة إعدادات وصفحة بداية متجاوبة، تحجيم مناسب للجوال، وأزرار <code>رجوع / للأمام / إعادة تحميل / الرئيسية / الإعدادات</code> داخل شريط العنوان مع خيار نقله للأسفل في وضع الهاتف.</li>
</ul>
</blockquote>

<p dir="rtl" align="right"><strong>TabYou</strong> هو متصفح متكامل يجمع بين قوة متصفحات سطح المكتب وسلاسة أجهزة أندرويد، مبني باستخدام <strong>Jetpack Compose</strong> ومحرك <strong>Mozilla GeckoView</strong>.</p>

<h2 dir="rtl" align="right">التثبيت والتحديث التلقائي</h2>

<ul dir="rtl" align="right">
  <li><strong>Obtainium (موصى به):</strong>
    <ol dir="rtl" align="right">
      <li>افتح Obtainium ← <strong>إضافة تطبيق</strong> ← الصق <code>https://github.com/Mr-ALA/tabyou-android</code></li>
      <li>أو استورد ملف <a href="https://raw.githubusercontent.com/Mr-ALA/tabyou-android/main/obtainium.json"><code>obtainium.json</code></a> مباشرة.</li>
    </ol>
  </li>
  <li><strong>التحميل المباشر لملف APK (<code>v0.6.12</code>):</strong> <a href="https://github.com/Mr-ALA/tabyou-android/releases/download/v0.6.12/TabYou-v0.6.12.apk"><code>TabYou-v0.6.12.apk</code></a></li>
  <li><strong>إصدارات GitHub:</strong> حمّل أي إصدار من <a href="https://github.com/Mr-ALA/tabyou-android/releases/latest"><strong>الإصدارات (Releases)</strong></a>.</li>
  <li><strong>التحديث من داخل التطبيق:</strong> من خلال <strong>الإعدادات ← التحديثات وحول التطبيق ← التحقق من التحديثات</strong> (مع شريط تقدم التحميل).</li>
</ul>

<h2 dir="rtl" align="right">أبرز المميزات</h2>

<ul dir="rtl" align="right">
  <li><strong>ملفات شخصية متعددة ومنفصلة بالكامل (<code>Profiles</code>):</strong> لكل مستخدم/ملف شخصي ملفات تعريف ارتباط (<code>contextId</code>)، مفضلة، سجل، قائمة قراءة، اختصارات بداية، خزنة كلمات مرور مشفرة، سكريبتات، وإعدادات وثيم مستقل، مع إمكانية قفل الملف بالبصمة/الرقم السري.</li>
  <li><strong>17 ثيم ولوحة ألوان (فاتح + داكن):</strong> ثيمات TabYou الأساسية، بالإضافة إلى 7 لوحات ألوان رسمية من <strong>Chrome</strong> و4 لوحات من <strong>Brave</strong>.</li>
  <li><strong>مساحات العمل وتقسيم الشاشة:</strong> تبويبات عمودية قابلة للطي (مخفية أو شريط أيقونات)، بحث فوري في التبويبات، سحب وإفلات، <strong>فروع تبويبات شجرية قابلة للطي</strong> (مع شارة عدد المخفية <code>+N</code>)، مجموعات تبويبات، تقسيم شاشة من 2 إلى 4 نوافذ (جنباً إلى جنب أو أعلى/أسفل) مع <strong>مشاركة مجموعة التقسيم</strong> و<strong>قوالب الجلسات المسماة</strong>، مزامنة التمرير للمقارنة (<code>Compare Scroll Sync</code>)، ووضع التركيز الكامل (<code>F11</code>).</li>
  <li><strong>خزنة كلمات المرور ومولد 2FA المدمج:</strong> تشفير عتادي عبر Android Keystore (<code>AES-256-GCM</code>)، حفظ وتحديث كلمات المرور تلقائياً، قفل بالبصمة أو الرقم السري، مولد رموز تحقق ثنائي <strong>TOTP (2FA)</strong> مدمج مع عداد 30 ثانية، فحص محلي لصحة كلمات المرور، ودعم الملء التلقائي للنظام واستيراد <code>.html</code>/<code>.csv</code> مع حذف ملف CSV تلقائياً بعد الاستيراد.</li>
  <li><strong>الخصوصية والحماية:</strong> حماية تتبع صارمة، <strong>إزالة معاملات التتبع من الروابط</strong> (<code>utm_*</code>، <code>fbclid</code>، <code>gclid</code>، <code>si</code>)، <strong>مركز أذونات المواقع</strong> (الكاميرا/الميكروفون/الموقع/الإشعارات)، خيار اختياري لـ<strong>إغلاق لافتات ملفات تعريف الارتباط تلقائياً</strong>، فاحص طلبات محجوبة (<code>Shield Network Inspector</code>)، أداة إخفاء العناصر باللمس، فاحص ملفات تعريف الارتباط والتخزين المحلي، و12 خادم DoH مسبق الإعداد + خادم مخصص.</li>
  <li><strong>الإضافات وأدوات المطورين:</strong> دعم إضافات Firefox <code>.xpi</code> من متجر AMO، مثبّت سكريبتات <code>.user.js</code> بنقرة واحدة، ووحدة تحكم <strong>Eruda</strong> مدمجة تعمل بدون إنترنت.</li>
  <li><strong>الوسائط والقراءة:</strong> <strong>متحكم وسائط مصغّر شامل</strong> في أسفل الشريط الجانبي (تشغيل/إيقاف مؤقت، كتم، بث/مشاركة رابط، ومساعد تنزيل الفيديو)، وضع صورة داخل صورة (<code>PiP</code>)، كتم صوت التبويب بنقرة، التحكم بسرعة الفيديو ومستوى الصوت حتى <code>200%</code>، وضع القراءة، <strong>قائمة قراءة بدون إنترنت</strong>، ترجمة الصفحات، حفظ كملف PDF، <strong>التقاط لقطة شاشة كاملة للصفحة (<code>PNG</code>)</strong>، خيار <strong>موقع سطح المكتب</strong> بمربع اختيار، ومدير تنزيلات محسّن مع <strong>مجلدات تنزيل مستقلة لكل ملف شخصي</strong>.</li>
  <li><strong>صفحات إدارة كاملة ومتجاوبة:</strong> مدير <strong>المفضلة</strong> (<code>tabyou://bookmarks</code> مع تصدير HTML)، مدير <strong>السجل</strong> (<code>tabyou://history</code> مقسّم بالتاريخ مع مسح بالساعة/24 ساعة/الكل)، ومدير <strong>التنزيلات</strong> (<code>tabyou://downloads</code> مع فلاتر وفتح ومشاركة وإعادة محاولة وحذف)، بالإضافة إلى <strong>اختصارات بحث مخصصة (<code>!bang</code>)</strong> وحاسبة ومحول وحدات فوري وشارة تكبير الموقع.</li>
  <li><strong>النسخ الاحتياطي والمزامنة المشفرة (<code>v3</code>):</strong> نسخ احتياطي واستعادة مشفرة (<code>Argon2id + AES-256-GCM</code>) عبر SAF أو WebDAV / Git (بإلزام <code>HTTPS</code>)، تشمل المفضلة، الخزنة، الملفات الشخصية، <strong>قوالب الجلسات</strong>، <strong>أذونات المواقع</strong>، و<strong>اختصارات البحث المخصصة</strong>، مع جدولة نسخ تلقائي (<code>WorkManager</code>).</li>
</ul>

</div>
