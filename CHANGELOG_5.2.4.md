# LaZine Prayer 5.2.4 — Changelog Sync Hotfix

## 🇪🇬 الجديد
- إصلاح سجل التغييرات في مركز التحديثات ليعرض ملاحظات الإصدار المطابق لأحدث APK منشور، بدل إعادة عرض سجل إصدار قديم.
- جعل ملف سجل التغييرات الخاص بكل إصدار هو المصدر المباشر لوصف إصدار GitHub؛ لن يُعاد استخدام وصف ثابت من إصدار سابق.
- تضمين تحسينات الأداء من 5.2.3: تقليل حركات البطاقات غير الضرورية، وإزالة حركة أرقام العد التنازلي كل ثانية، وتخفيف انتقال الشاشات.

## 🇬🇧 What's new
- Fixed Update Center release notes to show the changelog matching the latest published APK instead of repeating an older release's notes.
- Each GitHub release now takes its description directly from that version's changelog file, preventing stale hard-coded release notes.
- Includes the 5.2.3 performance improvements: fewer unnecessary card animations, no per-second countdown digit animation, and lighter screen transitions.

## Verification
- GitHub Actions must build both Android variants and pass APK integrity, alignment, signature, and package metadata checks before publication.
- Real-device scrolling and tap latency still require device profiling.
