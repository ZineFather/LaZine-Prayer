# LaZine Prayer 5.2.6 — Prayer Timing Precision Hotfix

## 🇪🇬 الجديد
- إصلاح تقريب موعد التنبيه إلى أقرب دقيقة؛ كان ذلك قد يقدّم أو يؤخر التنبيه حتى نحو 30 ثانية عن الوقت المحسوب.
- جدولة تنبيهات الصلاة باستخدام الثواني والمللي ثانية الناتجة من الحساب الفلكي بدل إسقاطها إلى الدقيقة فقط.
- إضافة اختبارات تلقائية لدقة الثواني والتعامل مع تجاوز منتصف الليل.
- الإبقاء على التنبيهات الدقيقة عبر Android AlarmManager عند منح إذن المنبهات والتذكيرات.

## 🇬🇧 What's new
- Fixed minute-only rounding in prayer alarm scheduling, which could shift an alarm by up to about 30 seconds from its calculated instant.
- Prayer alarms now preserve the calculated seconds and milliseconds.
- Added automated tests for sub-minute precision and midnight rollover.
- Exact Android alarm scheduling remains dependent on the Alarms & reminders permission.

## Important accuracy note
- Prayer times depend on the selected city coordinates and calculation method. Exact agreement with a local mosque requires matching its published method and any local adjustments.
- Android can only deliver exact alarms when the required system permission is granted; device restrictions and audio startup can still add playback latency.
- GitHub Actions verifies builds and automated tests; real-world timing and playback latency still require a physical-device comparison with a trusted local timetable.
