# LaZine Prayer 5.2.3 — UI Performance Hotfix

## Arabic
- تقليل التقطيع أثناء التمرير بإزالة تحريكات تغيير حجم البطاقات غير الضرورية.
- إزالة حركة تبديل أرقام العد التنازلي التي كانت تعمل كل ثانية وتضيف حملًا متكررًا على الواجهة.
- جعل الانتقال بين الشاشات أسرع وأخف مع الحفاظ على تلاشي بسيط.
- لا تغيير على مواقيت الصلاة أو التنبيهات أو إعدادات المستخدم.

## English
- Reduced unnecessary card size animations that could cause scroll jank.
- Removed the per-second countdown digit animation to avoid repeated animation work.
- Shortened screen navigation transitions while retaining a subtle fade.
- Prayer calculations, alarms, and user settings remain unchanged.

## Verification
- GitHub Actions build and APK integrity/signature checks are required before release.
- Real-device frame pacing and tap latency still require Android device profiling; a successful build alone cannot prove zero UI jank.
