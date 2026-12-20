# Orbit Dash

**صاحب المشروع • فهاد القحطاني**

[تحميل Orbit Dash 0.9 للأندرويد (APK)](https://github.com/fahaad1/Accord-Earth-Launcher/releases/download/v0.9/Orbit-Dash-0.9.apk)

![واجهة Orbit Dash الليلية على شاشة هوندا أكورد 2022](docs/Orbit-Night.jpg)

**Release and compatibility update · 20 December 2026**

Orbit Dash is an Arabic and English launcher for Android car head units. It displays GPS speed, Gregorian and Hijri dates, and a choice of 30 vehicle makes. GitHub recorded 9 APK downloads across [four preview releases](https://github.com/fahaad1/Accord-Earth-Launcher/releases) (v0.6 to v0.9), including 3 for v0.9. [Automated tests](https://github.com/fahaad1/Accord-Earth-Launcher/blob/v0.9/checks/DashboardTest.java) check GPS readings and layout calculations at 10 resolutions and three scale settings. The next step is to use [head unit compatibility reports](https://github.com/fahaad1/Accord-Earth-Launcher/issues/2) to reproduce problems such as clipped Arabic text and stale GPS readings after sleep, then add regression tests for them.

<details>
<summary>إعدادات العرض على شاشة السيارة · Display settings</summary>

![خيارات حجم الأرض والساعة والوضع الليلي وفحص التحديثات](docs/Orbit-Settings.jpg)

</details>

### مقارنة قراءة GPS · GPS speed comparison

ظهرت قراءة **127 كم/س** على Orbit Dash وعلى عداد GPS في الجوال في نفس اللقطة.

<img src="docs/Orbit-Dash-GPS-Comparison.jpg" alt="Orbit Dash and the phone GPS speedometer both show 127 km/h" width="440">

Orbit Dash and the phone GPS speedometer both displayed **127 km/h** in this photo.

بدأت الفكرة من شاشة أندرويد في أكورد 2022. كيف تظهر على شاشتك؟

[شارك تجربتك بالعربي أو الإنجليزي](https://github.com/fahaad1/Accord-Earth-Launcher/issues/2) · [شارك على X](https://twitter.com/intent/tweet?text=%D9%85%D9%86%20%D8%B4%D8%A7%D8%B4%D8%A9%20%D8%A3%D9%83%D9%88%D8%B1%D8%AF%202022%20%D8%A8%D8%AF%D8%A3%D8%AA%20%D9%81%D9%83%D8%B1%D8%A9%20Orbit%20Dash%20%F0%9F%8C%8D%0A%D8%AA%D8%B7%D8%A8%D9%8A%D9%82%20%D9%84%D8%B4%D8%A7%D8%B4%D8%A7%D8%AA%20%D8%A3%D9%86%D8%AF%D8%B1%D9%88%D9%8A%D8%AF%20%D9%8A%D8%AC%D9%85%D8%B9%20%D8%A7%D9%84%D8%B3%D8%A7%D8%B9%D8%A9%20%D9%88%D8%A7%D9%84%D8%AA%D8%A7%D8%B1%D9%8A%D8%AE%20%D8%A7%D9%84%D9%87%D8%AC%D8%B1%D9%8A%20%D9%88%D8%A7%D9%84%D9%85%D9%8A%D9%84%D8%A7%D8%AF%D9%8A%20%D9%88%D8%B3%D8%B1%D8%B9%D8%A9%20GPS%20%D8%A7%D9%84%D8%AA%D9%82%D8%B1%D9%8A%D8%A8%D9%8A%D8%A9.%20%D9%8A%D8%AF%D8%B9%D9%85%20%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%20%D9%88%D8%A7%D9%84%D8%A5%D9%86%D8%AC%D9%84%D9%8A%D8%B2%D9%8A.%0A%D8%AC%D8%B1%D9%91%D8%A8%D9%87%20%D9%88%D8%A7%D9%84%D8%B3%D9%8A%D8%A7%D8%B1%D8%A9%20%D9%88%D8%A7%D9%82%D9%81%D8%A9%20%D9%88%D8%B9%D9%84%D9%91%D9%85%D9%86%D9%8A%20%D9%88%D8%B4%20%D9%86%D9%88%D8%B9%20%D8%B4%D8%A7%D8%B4%D8%AA%D9%83%20%D9%88%D9%87%D9%84%20%D8%B8%D9%87%D8%B1%20%D9%83%D9%84%20%D8%B4%D9%8A%D8%A1%20%D8%A8%D9%88%D8%B6%D9%88%D8%AD%D8%9F%0Ahttps%3A%2F%2Fgithub.com%2Ffahaad1%2FAccord-Earth-Launcher%2Fissues%2F2) · [شارك على تيليجرام](https://t.me/share/url?url=https%3A%2F%2Fgithub.com%2Ffahaad1%2FAccord-Earth-Launcher%2Fissues%2F2&text=%D8%AC%D8%B1%D9%91%D8%A8%20Orbit%20Dash%20%D8%B9%D9%84%D9%89%20%D8%B4%D8%A7%D8%B4%D8%A9%20%D8%A3%D9%86%D8%AF%D8%B1%D9%88%D9%8A%D8%AF%20%D8%A7%D9%84%D8%B3%D9%8A%D8%A7%D8%B1%D8%A9%20%D9%88%D8%B4%D8%A7%D8%B1%D9%83%D9%86%D8%A7%20%D9%86%D9%88%D8%B9%20%D8%B4%D8%A7%D8%B4%D8%AA%D9%83)

[Try Orbit Dash 0.8 and report how it fits your Android head unit](https://github.com/fahaad1/Accord-Earth-Launcher/issues/2)

[![Build APK](https://github.com/fahaad1/Accord-Earth-Launcher/actions/workflows/build.yml/badge.svg)](https://github.com/fahaad1/Accord-Earth-Launcher/actions/workflows/build.yml)

واجهة أفقية لشاشات أندرويد في السيارة، تتيح لك عرض اسم سيارتك فوق الساعة. تعرض الأرض ليلًا والوقت والتاريخ بالعربي وسرعة GPS التقريبية. تعمل كتطبيق مستقل أو واجهة رئيسية اختيارية.

[تحميل نسخة تجريبية](https://github.com/fahaad1/Accord-Earth-Launcher/releases/download/v0.9/Orbit-Dash-0.9.apk) · [الإبلاغ عن مشكلة](https://github.com/fahaad1/Accord-Earth-Launcher/issues/new?body=Head%20unit%20%2F%20%D8%A7%D9%84%D8%B4%D8%A7%D8%B4%D8%A9%3A%0AAndroid%20version%20%2F%20%D8%A5%D8%B5%D8%AF%D8%A7%D8%B1%20%D8%A3%D9%86%D8%AF%D8%B1%D9%88%D9%8A%D8%AF%3A%0AResolution%20%2F%20%D8%A7%D9%84%D8%AF%D9%82%D8%A9%3A%0ABuild%20%2F%20%D8%B1%D9%82%D9%85%20%D8%A7%D9%84%D8%A8%D9%86%D8%A7%D8%A1%3A%0ASteps%20%2F%20%D8%A7%D9%84%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%3A%0AExpected%20%2F%20%D8%A7%D9%84%D9%85%D8%AA%D9%88%D9%82%D8%B9%3A%0AActual%20%2F%20%D8%A7%D9%84%D9%86%D8%AA%D9%8A%D8%AC%D8%A9%3A%0A) · [English](#english)

## التحديثات

**0.9 التجريبية:** ساعة بنظام 12 ساعة، وعبارة «الحياة أمل» بجانب وحدة السرعة، وبطاقة الصوت للتشغيل والإيقاف المؤقت. يمكن تثبيت 0.9 كتحديث فوق 0.8.

تتثبت 0.8 بجانب النسخة القديمة، وتحتاج ضبط خياراتك مرة أخرى. إذا كانت 0.7 واجهتك الرئيسية، اختر 0.8 بدلها من إعدادات الساعة. بداية من 0.8 أصبحت الحزمة ثابتة والتوقيع موحدًا.

عندما تكون الواجهة مفتوحة، تفحص وجود إصدار جديد عند الاتصال وبشكل دوري. اضغط التنبيه للاطلاع على التفاصيل أو التأجيل يومًا كاملًا. للفحص اليدوي اضغط **الساعة ← فحص التحديثات**. يتم تحميل الملف بعد موافقتك والتحقق من بصمته وتوقيعه ثم يفتح مثبّت أندرويد. قد يطلب النظام السماح بالتثبيت من هذا التطبيق. حدّث والسيارة متوقفة.

## التشغيل مع الشاشة

والسيارة متوقفة، افتح Orbit Dash 0.8 واضغط الساعة ثم **الواجهة الرئيسية** واختر **Orbit Dash 0.8**. إذا ظهر خيار «دائمًا» اختره. جرّب زر الهوم. للرجوع اختر واجهتك السابقة من القائمة نفسها. اضغط على الأرض لفتح التطبيقات أو اختر **التطبيقات** من إعدادات الساعة.

قد تمنع بعض الشاشات تغيير الواجهة أو تستأنف آخر تطبيق عند الاستيقاظ من السكون. إذا فتح النظام الإعدادات العامة، ابحث عن التطبيقات الافتراضية ثم تطبيق الشاشة الرئيسية.

## تجربة 0.8

تظهر الماركات في شبكة بثلاثة أعمدة. اضغط على الساعة لتعديل أحجام الأرض والساعة والوضع الليلي مباشرة. يوضح اللون الأزرق الخيار الحالي. تثبّت نسخة Orbit Dash 0.8 كتطبيق منفصل بإعدادات جديدة.

عند الفتح الأول اختر ماركة السيارة من 30 ماركة، أو اختر «اسم مخصص» لكتابة اسمك المفضل مثل «هوندا أكورد 2022». يمكنك تخطّي الاختيار. اضغط على الاسم فوق الساعة أو اختر زر السيارة من إعدادات الساعة لتغييره أو إخفائه. يُحفظ اختيارك محليًا لتخصيص العرض فقط ولا يربط التطبيق بأنظمة السيارة.

ثبّت **Orbit Dash** بجانب الإصدار السابق. اضغط على الساعة والسيارة متوقفة لتغيير اللغة وحجم الساعة وحجم الأرض وإعدادات الموقع. لكل من الساعة والأرض ثلاثة أحجام. يخفت عرض التطبيق تلقائيًا من ٦ مساءً إلى ٦ صباحًا بتوقيت الشاشة. يمكنك اختيار التشغيل الدائم أو الإيقاف. تبقى اختياراتك محفوظة على الجهاز.

![رسم توضيحي لوضعي العرض • Dashboard layout illustration](docs/layouts.svg)

هذه رسمة لتوضيح توزيع العناصر. تختلف تفاصيل الأرض والتاريخ على الجهاز.

## تجربة التطبيق

1. والسيارة متوقفة، [نزّل ملف APK مباشرة](https://github.com/fahaad1/Accord-Earth-Launcher/releases/download/v0.8/Orbit-Dash-0.8.apk).
2. ثبّت التطبيق وافتح **Orbit Dash 0.8**. تقدر تحتفظ بالنسخة السابقة.
3. فعّل الموقع الدقيق لعرض السرعة. تقدر تستخدم الساعة والتاريخ بدون الموقع.

يحتاج التطبيق أندرويد 6 أو أحدث. يظهر تاريخ أم القرى من أندرويد 7. التوافق مع الشاشات الأخرى يحتاج تجربة.

| ما يظهر على الشاشة | معناه |
| --- | --- |
| — | لا توجد قراءة سرعة حديثة. تحقق من إذن الموقع وإشارة GPS. |
| 0 | بعد التقريب، تُعرض السرعات من صفر إلى ٢ كم/س كصفر لتقليل الاهتزاز أثناء الوقوف. يشمل ذلك الحركة البطيئة جدًا. |
| سرعة بسيطة أثناء الوقوف | قد تتذبذب قراءة GPS، خصوصًا داخل المواقف. |

مصدر السرعة هو GPS في الشاشة. التطبيق لا يقرأ عداد السيارة. اعتمد على عداد السيارة أثناء القيادة.

## English

A landscape Android dashboard for car head units. It displays a night Earth view, a 24-hour clock, Arabic or English Gregorian and Umm al-Qura dates, and estimated GPS speed in km/h. While parked, tap the clock → Home app → Orbit Dash 0.8 to make it your default launcher. Select the original launcher there to switch back. Tap Earth for apps. Some head units lock Home or resume the last app after sleep.

**0.8 preview.** Install alongside earlier builds. Choose one of 30 makes, enter a custom name or skip. Tap the name above the clock or tap the Car button in settings to edit or hide it. Your choice stays on the device and only changes the displayed label. Tap the clock while parked to switch language, choose from three clock sizes and three Earth sizes, set night dimming or access GPS settings. Auto dims only this dashboard from 18:00 until 06:00 local device time. Choose On or Off to override it. Settings persist locally. The static globe uses brighter terrain, a soft blue rim and mipmaps.

[Download the preview APK](https://github.com/fahaad1/Accord-Earth-Launcher/releases/download/v0.8/Orbit-Dash-0.8.apk) and install while parked. Android 6+ is required. The Hijri date requires Android 7+.

**Location and privacy.** Precise location enables speed readings. The app requests GPS updates while active and removes the listener on pause. The app contacts GitHub for version checks while visible and to download updates you request. The requests do not include GPS coordinates or your vehicle label. To check manually, tap the clock → Check for updates. The Android installer requires your confirmation. Version 0.8 starts a new package and does not import 0.7 settings. A dash means no current speed reading. Rounded readings of 0–2 km/h display as zero, including very slow movement. GPS may drift at rest. Use the vehicle speedometer for driving.

### Display controls

Tap the clock to adjust globe size, clock size and night mode in one panel. Blue indicates the current choice. Tap the badge to change vehicles. The 30 choices include 21 local marks from [Cardog Icons](https://icons.cardog.ai/) and nine text labels. The marks identify vehicles and imply no affiliation. See [credits](CREDITS.md).

## Build from source

Use JDK 17, Gradle 8.9 and Android SDK Platform 35. From the repository root, run the commands in the [Bundle Earth texture step](https://github.com/fahaad1/Accord-Earth-Launcher/blob/main/.github/workflows/build.yml) to populate `app/src/main/assets` with the two textures from the three.js examples. Then run the following command.

```sh
gradle assembleRelease
```

Output: `app/build/outputs/apk/release/app-release-unsigned.apk`. Sign production builds offline using the same private key, increment versionCode and verify the published APK before updating update.json (code, version, sha256, ar, en). Never commit signing keys. The workflow downloads the textures at build time. Check upstream asset terms before redistribution.

## Test and contribute

The Android preBuild task runs the car name, speed, night schedule and layout checks automatically. To run the same checks separately with JDK 17 on a POSIX shell, use the following command.

```sh
sh test.sh
```

For other head units, please [share a compatibility report](../../issues/new?template=compatibility.md) after testing.

These are suggested checks, not verified hardware results. Test while parked or use an emulator.

| Scenario | Expected behavior |
| --- | --- |
| Tap clock, change language and zoom, reopen | Both selections persist. |
| Select Toyota and restart, then change language | The badge persists and switches between Toyota and تويوتا. |
| Skip or hide the make | Orbit Dash appears. Tap it to choose again. |
| Deny location | Clock and Gregorian date remain visible. Speed shows a dash. |
| Supply a fresh GPS speed of 10 m/s in an emulator | Display reads 36 km/h. |
| Stop sending fixes | Speed clears on the next clock tick after five seconds without a fresh reading. |
| Switch apps and return | The old speed is cleared until a fresh fix arrives. |
| Compare Android 6 and 7 | Android 6 shows only the Gregorian date. Android 7 displays the Hijri date. |

[Report a bug](https://github.com/fahaad1/Accord-Earth-Launcher/issues/new?body=Head%20unit%20%2F%20%D8%A7%D9%84%D8%B4%D8%A7%D8%B4%D8%A9%3A%0AAndroid%20version%20%2F%20%D8%A5%D8%B5%D8%AF%D8%A7%D8%B1%20%D8%A3%D9%86%D8%AF%D8%B1%D9%88%D9%8A%D8%AF%3A%0AResolution%20%2F%20%D8%A7%D9%84%D8%AF%D9%82%D8%A9%3A%0ABuild%20%2F%20%D8%B1%D9%82%D9%85%20%D8%A7%D9%84%D8%A8%D9%86%D8%A7%D8%A1%3A%0ASteps%20%2F%20%D8%A7%D9%84%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%3A%0AExpected%20%2F%20%D8%A7%D9%84%D9%85%D8%AA%D9%88%D9%82%D8%B9%3A%0AActual%20%2F%20%D8%A7%D9%84%D9%86%D8%AA%D9%8A%D8%AC%D8%A9%3A%0A) in Arabic or English. Include the head unit, Android version, resolution, build, steps and expected versus actual behavior. Remove personal details and route information from screenshots. For a pull request, describe the change and which checks you ran.
