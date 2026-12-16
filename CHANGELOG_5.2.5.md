# LaZine Prayer 5.2.5 — Instant Navigation Hotfix

## 🇪🇬 الجديد
- إزالة حركة الانتقال بين الشاشات حتى تظهر الإعدادات والصفحات فور الضغط دون انتظار انتهاء الحركة.
- إزالة تحريك أرقام العد التنازلي كل ثانية.
- إزالة تحريك تغيير حجم البطاقات المتبقي لتقليل التأخير أثناء التفاعل والتمرير.
- لا تغيير على حساب مواقيت الصلاة أو مواعيد التنبيهات أو إعدادات المستخدم.

## 🇬🇧 What's new
- Removed animated screen transitions so Settings and other pages appear immediately after a tap.
- Removed per-second countdown digit transitions.
- Removed remaining card size animations to reduce interaction and scrolling overhead.
- Prayer calculations, alarm schedules, and user settings are unchanged.

## Verification
- Both Android variants must build and pass APK integrity and signing checks in GitHub Actions.
- Actual tap latency and frame pacing still require profiling on a physical Android device.
