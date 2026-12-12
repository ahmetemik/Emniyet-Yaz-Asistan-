# Emniyet Yazı Asistanı — başlangıç prototipi

Bu paket, Android Studio ile açılabilecek bir Kotlin/Jetpack Compose başlangıç projesidir.

## Şu anda bulunanlar
- Android ana ekranı
- Manuel soruşturma dosyası adı oluşturma
- Çoklu belge seçimi (fotoğraf/PDF/DOCX dosya seçici)
- Seçilen görsellerde cihaz üzerinde ML Kit OCR denemesi
- Basit belge listesi ve metin önizlemesi

## Henüz bulunmayanlar
Bu ilk prototip üretime hazır değildir. Kalıcı/şifreli belge veritabanı, PDF ve DOCX metin çıkarma, 50+ şablon sınıflandırma, olay-şablon eşleştirme, otomatik resmî yazı üretimi, Word/PDF dışa aktarma, biyometrik kilit ve kapsamlı testler sonraki geliştirme aşamalarıdır.

## Derleme
1. Android Studio'da projeyi açın.
2. Gradle senkronizasyonunu tamamlayın.
3. Android SDK 35 ve JDK 17 kurulu olsun.
4. Build > Build Bundle(s) / APK(s) > Build APK(s) seçin.
5. Önce test cihazında deneyin.

## Gizlilik notu
Bu prototip dosya seçiciden seçilen görselleri OCR için cihazdaki ML Kit'e verir; ağ üzerinden belge gönderme özelliği eklenmemiştir. Ancak henüz şifreli kalıcı arşiv veya kurumsal güvenlik sertifikasyonu içermez. Gerçek soruşturma/kişisel veri içeren belgelerle kullanmadan önce güvenlik, mevzuat ve kurum politikaları bakımından geliştirilip test edilmelidir.


## Bilgisayar olmadan APK derleme (GitHub Actions)
1. ZIP içeriğini GitHub'da yeni bir repository'ye yükleyin.
2. Repository > Actions sekmesine gidin.
3. "Build Android APK" iş akışını seçin ve "Run workflow" düğmesine basın.
4. İşlem tamamlanınca çalışmanın altındaki Artifacts bölümünden APK paketini indirin.
5. İndirilen artifact ZIP dosyasını telefonda açıp `app-debug.apk` dosyasını kurun.

Not: GitHub hesabı gerekir. APK debug imzalıdır; mağazada yayımlanacak ticari sürüm için ayrıca güvenli release imzası ve test gerekir.
