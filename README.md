# Accord Earth Launcher

[![Build APK](https://github.com/fahaad1/Accord-Earth-Launcher/actions/workflows/build.yml/badge.svg)](https://github.com/fahaad1/Accord-Earth-Launcher/actions/workflows/build.yml)

واجهة أفقية لشاشات أندرويد في السيارة، صُممت لشاشة TS18 في هوندا أكورد. تعرض الأرض ليلًا والوقت والتاريخ بالعربي وسرعة GPS التقريبية. تُفتح كتطبيق مستقل ولا تستبدل الشاشة الرئيسية للنظام.

[تحميل نسخة تجريبية](https://github.com/fahaad1/Accord-Earth-Launcher/actions/workflows/build.yml) · [الإبلاغ عن مشكلة](https://github.com/fahaad1/Accord-Earth-Launcher/issues/new?body=Head%20unit%20%2F%20%D8%A7%D9%84%D8%B4%D8%A7%D8%B4%D8%A9%3A%0AAndroid%20version%20%2F%20%D8%A5%D8%B5%D8%AF%D8%A7%D8%B1%20%D8%A3%D9%86%D8%AF%D8%B1%D9%88%D9%8A%D8%AF%3A%0AResolution%20%2F%20%D8%A7%D9%84%D8%AF%D9%82%D8%A9%3A%0ABuild%20%2F%20%D8%B1%D9%82%D9%85%20%D8%A7%D9%84%D8%A8%D9%86%D8%A7%D8%A1%3A%0ASteps%20%2F%20%D8%A7%D9%84%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%3A%0AExpected%20%2F%20%D8%A7%D9%84%D9%85%D8%AA%D9%88%D9%82%D8%B9%3A%0AActual%20%2F%20%D8%A7%D9%84%D9%86%D8%AA%D9%8A%D8%AC%D8%A9%3A%0A) · [English](#english)

## الجديد في 0.2

اضغط على الساعة والسيارة متوقفة لتغيير اللغة، أو التبديل بين الأرض المكبّرة والكاملة، أو فتح إعدادات الموقع. يحفظ التطبيق اللغة وحجم الأرض على الشاشة. يبدأ بالعربية والأرض المكبّرة.

![رسم توضيحي لوضعي العرض • Dashboard layout illustration](docs/layouts.svg)

هذه رسمة لتوضيح توزيع العناصر. تختلف تفاصيل الأرض والتاريخ على الجهاز.

## تجربة التطبيق

1. والسيارة متوقفة، افتح رابط التحميل وسجّل دخولك إلى GitHub. اختر أحدث عملية بناء ناجحة على فرع `main` بعلامة خضراء.
2. من **Artifacts** نزّل **Accord-Earth** وفك ضغط الملف. انقل ملف APK إلى الشاشة وثبّته، ثم افتح **Accord Earth**.
3. فعّل الموقع الدقيق لعرض السرعة. تقدر تستخدم الساعة والتاريخ بدون الموقع.

يحتاج التطبيق أندرويد 6 أو أحدث. يظهر تاريخ أم القرى من أندرويد 7. التوافق مع الشاشات الأخرى يحتاج تجربة.

| ما يظهر على الشاشة | معناه |
| --- | --- |
| — | لا توجد قراءة سرعة حديثة. تحقق من إذن الموقع وإشارة GPS. |
| 0 | وصلت قراءة تقرّب إلى صفر كم/س. |
| سرعة بسيطة أثناء الوقوف | قد تتذبذب قراءة GPS، خصوصًا داخل المواقف. |

مصدر السرعة هو GPS في الشاشة. التطبيق لا يقرأ عداد السيارة. اعتمد على عداد السيارة أثناء القيادة.

## English

A landscape Android dashboard designed for the Honda Accord TS18 head unit. It displays a night Earth view, a 24-hour clock, Arabic or English Gregorian and Umm al-Qura dates, and estimated GPS speed in km/h. It opens as a standalone app. It does not register as a default Android Home app.

**0.2 controls.** Tap the clock while parked to switch languages, change the globe framing or access GPS settings. Both display choices persist locally. The globe is static and renders on a background thread. The diagram above illustrates the layouts.

**Try a debug build.** Sign in to GitHub, open [Build APK](https://github.com/fahaad1/Accord-Earth-Launcher/actions/workflows/build.yml), choose a successful main run and download **Accord-Earth** under **Artifacts**. Extract the ZIP and install the APK while parked. Android 6+ is required. The Hijri date requires Android 7+.

**Location and privacy.** Precise location enables speed readings. The app requests GPS updates while active and removes the listener on pause. It declares no internet permission. A dash means no current speed reading. A zero means a reading rounded to zero. GPS may drift at rest. Use the vehicle speedometer for driving.

## Build from source

Use JDK 17, Gradle 8.9 and Android SDK Platform 35. From the repository root, run the commands in the [Bundle Earth texture step](https://github.com/fahaad1/Accord-Earth-Launcher/blob/main/.github/workflows/build.yml) to populate `app/src/main/assets` with the two textures from the three.js examples. Then run:

```sh
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`. The workflow downloads the textures at build time. Check upstream asset terms before redistribution.

## Test and contribute

Run the speed and layout checks on a JDK without an Android device.

```sh
out=$(mktemp -d)
javac -d "$out" app/src/main/java/com/accord/earth/Dashboard.java checks/DashboardTest.java
java -cp "$out" com.accord.earth.DashboardTest
```

For other head units, please [share a compatibility report](../../issues/new?template=compatibility.md) after testing.

These are suggested checks, not verified hardware results. Test while parked or use an emulator.

| Scenario | Expected behavior |
| --- | --- |
| Tap clock, change language and zoom, reopen | Both selections persist. |
| Deny location | Clock and Gregorian date remain visible. Speed shows a dash. |
| Supply a fresh GPS speed of 10 m/s in an emulator | Display reads 36 km/h. |
| Stop sending fixes | Speed clears on the next clock tick after five seconds without a fresh reading. |
| Switch apps and return | The old speed is cleared until a fresh fix arrives. |
| Compare Android 6 and 7 | Android 6 shows only the Gregorian date. Android 7 displays the Hijri date. |

[Report a bug](https://github.com/fahaad1/Accord-Earth-Launcher/issues/new?body=Head%20unit%20%2F%20%D8%A7%D9%84%D8%B4%D8%A7%D8%B4%D8%A9%3A%0AAndroid%20version%20%2F%20%D8%A5%D8%B5%D8%AF%D8%A7%D8%B1%20%D8%A3%D9%86%D8%AF%D8%B1%D9%88%D9%8A%D8%AF%3A%0AResolution%20%2F%20%D8%A7%D9%84%D8%AF%D9%82%D8%A9%3A%0ABuild%20%2F%20%D8%B1%D9%82%D9%85%20%D8%A7%D9%84%D8%A8%D9%86%D8%A7%D8%A1%3A%0ASteps%20%2F%20%D8%A7%D9%84%D8%AE%D8%B7%D9%88%D8%A7%D8%AA%3A%0AExpected%20%2F%20%D8%A7%D9%84%D9%85%D8%AA%D9%88%D9%82%D8%B9%3A%0AActual%20%2F%20%D8%A7%D9%84%D9%86%D8%AA%D9%8A%D8%AC%D8%A9%3A%0A) in Arabic or English. Include the head unit, Android version, resolution, build, steps and expected versus actual behavior. Remove personal details and route information from screenshots. For a pull request, describe the change and which checks you ran.
