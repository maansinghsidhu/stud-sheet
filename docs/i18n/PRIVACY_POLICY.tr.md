# Gizlilik Politikası — StudSheet (`com.northfield.studsheet`)

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adres:** 89 Queens Head Road, Birmingham, Birleşik Krallık  
**Çevrimiçi Politika URL\'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Yerel Öncelikli Çevrimdışı Çalışma
StudSheet varsayılan olarak %100 çevrimdışı çalışır. Tüm alçıpan metrajları, boşluklar, iskelet hesaplamaları, birim fiyat listeleri ve iş geçmişleri, cihazınızda yerel olarak Room SQLite ve Android DataStore içinde saklanır. Hesap kaydı gerektirmiyoruz ve StudSheet herhangi bir reklam SDK'sı veya üçüncü taraf analiz takipçisi içermez.

## 2. İsteğe Bağlı Google ile Giriş ve Bulut Senkronizasyonu (Pro)
Projeler cihazlar arasında senkronize etmek için Google Credential Manager aracılığıyla giriş yapmayı seçerseniz, StudSheet Firebase Identity Platform (`stud-sheet-wo23f` kiracısı) kullanarak kimlik doğrulaması yapar ve yalnızca senkronize edilmiş metraj kayıtlarınızı Cloud Firestore'daki (`stud-sheet`) özel `users/{uid}` yolunuz altında saklar. Yerel verilerinizi sağlam bırakarak istediğiniz zaman çıkış yapabilirsiniz.

## 3. İsteğe Bağlı Yapay Zeka Kat Planı ve Duvar Fotoğrafı Çıkarıcı (Pro)
İzin gerektirmeyen Android Fotoğraf Seçici (`PickVisualMedia`) aracılığıyla bir kat planı veya iskelet duvar fotoğrafı seçtiğinizde, StudSheet oda boyutlarını ve açıklıkları çıkarmak için yalnızca seçilen o görüntüyü Firebase AI Logic (`gemini-2.5-flash`) servisine gönderir. StudSheet, `READ_MEDIA_IMAGES` veya `CAMERA` gibi geniş izinler talep etmez.

## 4. Google Play Faturalandırma
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri yalnızca Google Play Billing aracılığıyla işlenir. Northfield Software LTD ödeme kartı bilgilerinizi asla almaz veya saklamaz.

## 5. İletişim ve Veri Silme
Senkronize edilmiş bulut verilerinin silinmesini talep etmek veya gizlilik soruları sormak için `maanindersinghsidhu@gmail.com` adresine başvurun.
