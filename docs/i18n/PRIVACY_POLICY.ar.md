# سياسة الخصوصية — StudSheet (`com.northfield.studsheet`)

**تاريخ السريان:** 27 ديسمبر 2026  
**المطور:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**العنوان:** 89 Queens Head Road, Birmingham, UK  
**رابط السياسة عبر الإنترنت:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. التشغيل دون اتصال بالإنترنت كأولوية محلية
يعمل StudSheet بدون اتصال بالإنترنت بنسبة 100% افتراضيًا. يتم تخزين جميع تقديرات ألواح الجدار الجاف، والفتحات الخشنة، وحسابات الإطارات، دفاتر أسعار الوحدات، وسجلات المشروع محليًا على جهازك في Room SQLite وAndroid DataStore. لا نطلب تسجيل حساب، ولا يحتوي StudSheet على أي حزم SDK للإعلانات أو متتبعات تحليلات الطرف الثالث.

## 2. تسجيل دخول Google الاختياري & مزامنة فريق السحابية (Pro)
إذا اخترت تسجيل الدخول عبر Google Credential Manager لمزامنة المشاريع عبر الأجهزة، يقوم StudSheet بالمصادقة باستخدام Firebase Identity Platform (المستأجر `stud-sheet-wo23f`) ويخزن فقط سجلات التقدير المتزامنة الخاصة بك تحت مسار `users/{uid}` الخاص بك في Cloud Firestore (`stud-sheet`). يمكنك تسجيل الخروج في أي وقت، مع ترك بياناتك المحلية كما هي.

## 3. استخراج مخطط الأرضية وصورة الجدار بالذكاء الاصطناعي الاختياري (Pro)
عندما تختار مخطط طابق أو صورة جدار مؤطر عبر منتقي صور الأندرويد بدون إذن (`PickVisualMedia`)، فإن StudSheet يرسل فقط تلك الصورة المحددة إلى Firebase AI Logic (`gemini-2.5-flash`) لاستخراج أبعاد الغرفة والفتحات الخشنة. لا يطلب StudSheet أذونات `READ_MEDIA_IMAGES` أو `CAMERA` الواسعة.

## 4. فواتير Google Play
تتم معالجة الاشتراكات داخل التطبيق وفتح القفل مدى الحياة حصريًا بواسطة فواتير Google Play. لا تتلقى شركة Northfield Software LTD أو تخزن تفاصيل بطاقة الدفع الخاصة بك.

## 5. الاتصال & حذف البيانات
لطلب حذف بيانات السحابة المتزامنة أو طرح أسئلة الخصوصية، اتصل بـ `maanindersinghsidhu@gmail.com`.
