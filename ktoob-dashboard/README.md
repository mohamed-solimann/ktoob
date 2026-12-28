# ktoob dashboard + worker (Cloudflare)

كود الـworker واللوحة، محفوظ هنا لأول مرة في 28 ديسمبر 2026.

- `worker.js` — الـworker نفسه (module، فيه `import DASHBOARD from "./<hash>-dashboard.html"`).
- `dashboard.html` — صفحة اللوحة، بترفعها اللوحة كـmodule اسمه `<hash>-dashboard.html`.
- `patch_worker.py` — الباتش اللي ضاف «صورة الكارت الكبير».
- `deploy2.py` — ينشر بأمان: بيجيب النسخة الحالية، يعدّل الـHTML بس، ويعيد الرفع بنفس الـmetadata.

## النشر
```
# التوكن في ملف 0600 من الـvault، والـID بتاع الحساب جوه السكربت
python3 deploy2.py
```
مهم: الـmetadata بتحمل الـKV binding والـcompatibility date بس، والـsecrets (٦) مش بتتبعت —
كلاودفلير بيسيبها زي ما هي. اتأكد من ده باختبار على سكربت تجريبي، واتأكد على الـworker الحقيقي بعد النشر
(Settings → Variables and Secrets فيها السبع متغيرات).
