# ktoob

مكتبة ملخصات كتب عربية، تقراها وتسمعها.

تطبيق أندرويد بـ Kotlin و Jetpack Compose، واجهة عربية من اليمين للشمال، وضع فاتح وداكن، وتصميم Liquid Glass باللون الأصفر.

## اللي في النسخة الأولى

- الرئيسية: ملخص الأسبوع، كمّل من حيث وقفت، تصنيفات، قائمة الكتب.
- استكشف: بحث + تصنيفات.
- صفحة الكتاب: قراءة طويلة بخط عربي مريح، شريط تقدم، حجم خط قابل للتغيير.
- المشغل: تشغيل وإيقاف، تقديم وتأخير، سرعة، تنزيل أوفلاين، وأزرار شاشة القفل عبر Media3 MediaSession.
- مكتبتي والإعدادات.

## المحتوى

ملخص «لا يمكن إيذائي» لديفيد جوجينز مكتوب بكلماتنا (~1000 كلمة، 11 قسمًا)، مع ملخصات أقصر لأربعة كتب أخرى. الملخصات بالمعنى، وليست ترجمة للكتب.

## البنية

`data/BookRepository.kt` فيه واجهة المستودع، والتنفيذ الحالي محلي (`LocalBookRepository`). الخطوة الجاية تنفيذ Firestore بنفس الشكل:

- `observeBooks()` من مجموعة `books`
- `observeBook(id)` من مستند واحد
- الصوت من Firebase Storage عبر رابط محفوظ في المستند، ويتنزّل للاستخدام أوفلاين

الواجهات مش هتحتاج تغيير.

## البناء

```
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## الحساب والمزامنة (تسجيل الدخول بجوجل)

التطبيق شغال بالكامل من غير حساب. اللي بيسجل دخول بحساب جوجل بيتحفظ تقدمه على حسابه ويرجع له على أي موبايل.

- التطبيق بيحفظ التقدم على الموبايل الأول (`AccountStore`)، وبعدين يبعته للسيرفر.
- تسجيل الدخول: Google Credential Manager، وبيرجّع ID token، والسيرفر (Cloudflare Worker في مجلد `ktoob-dashboard`) بيتحقق منه على مفاتيح جوجل العامة. مفيش أي مفتاح سري في التطبيق ولا في الصفحة.
- نقاط النهاية: `POST /api/auth/google`، `GET|PUT /api/progress`، `GET /api/accounts` (بجلسة الأدمن)، وصفحة الخصوصية على `/privacy`.

### خطوات التهيئة (لمرة واحدة)

1. في Google Cloud Console: شاشة موافقة OAuth من نوع External، وحالتها **In production**، مع لينك سياسة الخصوصية `https://ktoob.mohamed-solimann01.workers.dev/privacy`.
2. إنشاء OAuth client من نوع **Android** بحزمة `com.soliman.ktoob` وبصمة SHA-1.
3. إنشاء OAuth client من نوع **Web** — الـ client id بتاعه هو اللي بيتحط في `GOOGLE_WEB_CLIENT_ID`.
4. تمرير الـ id وقت البناء: `-PktoobGoogleClientId=XXXX.apps.googleusercontent.com` أو في `gradle.properties`.
5. على السيرفر: `npx wrangler secret put GOOGLE_CLIENT_ID` بنفس القيمة (بيتحقق منها كـ `aud`).

### لما ننشر على Google Play

Play بيعيد توقيع التطبيق بمفتاح جوجل، فبصمة الـ debug مش هتنفع هناك. الخطوة الوحيدة المطلوبة: إضافة **SHA-1 بتاع Play App Signing** (من Play Console ← App integrity) لنفس OAuth client الأندرويد. مفيش أي تغيير في الكود ولا في الـ client id، فمش محتاج بناء جديد — بس إضافة البصمة.
