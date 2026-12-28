# Gizlilik Politikası — KitSheet

**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Paket:** `com.northfield.kitsheet`  
**Yürürlük Tarihi:** 28 Aralık 2026

## 1. Çevrimdışı Öncelikli Depolama
KitSheet; Pelican çanta envanterlerinizi, ekipman seri numaralarınızı, günlük ücret ön ayarlarınızı ve çekim çağrı cetvellerinizi Android Room ve DataStore kullanarak cihazınızda yerel olarak depolar. Temel özellikleri kullanmak için hiçbir hesap veya oturum açma gerekmez.

## 2. Kamera İzni
`android.permission.CAMERA` münhasıran, ekipman etiketlerini veya çanta içeriklerini fotoğraflamak için uygulama içi Seri &amp; Çanta Tarayıcısını açtığınızda kullanılır. Pro modunda Gemini AI analizini açıkça tetiklemediğiniz sürece fotoğraflar asla yüklenmez.

## 3. İsteğe Bağlı Bulut Eşitleme &amp; Gemini AI (Pro)
Pro Ayarları'nda Google ile oturum açmayı seçerseniz, verileriniz Firebase Identity Platform (`kit-sheet-mjbgx`) aracılığıyla doğrulanır ve yalnızca Cloud Firestore'daki (`kit-sheet`) özel kullanıcı kaydınızla eşitlenir. Gemini AI özet veya çanta fotoğrafı çıkarımı kullanırken, gönderilen metin veya görseller yalnızca yapılandırılmış çağrı cetveli veya seri verilerini döndürmek için Firebase AI Logic (`gemini-2.5-flash`) aracılığıyla işlenir.

## 4. Satın Alımlar &amp; Reklamlar
Uygulama içi abonelikler ve ömür boyu kilit açmaları, Google Play Faturalandırma aracılığıyla güvenli bir şekilde işlenir. KitSheet **sıfır üçüncü taraf reklam SDK'sı** ve **sıfır davranışsal izleme** içerir.

## 5. İletişim &amp; Veri Silme
İsteğe bağlı bulut eşitlenmiş kayıtların silinmesini istemek veya gizlilik soruları sormak için `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.