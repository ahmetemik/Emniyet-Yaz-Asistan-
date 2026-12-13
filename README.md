# Emniyet Yazı Asistanı – temiz Android başlangıç projesi

Bu ZIP, GitHub deposuna aktarılmak üzere hazırlanmış Android başlangıç projesidir.

## İçerik
- Dosya/olay kaydı oluşturma
- Dosyaya not ekleme
- Telefonun dosya seçicisinden PDF, fotoğraf veya belge ekleme
- Uygulama verilerini cihazın özel alanında saklama

## Henüz bulunmayan özellikler
OCR, otomatik belge sınıflandırma, resmi yazışma şablonları ve Word/PDF rapor üretimi henüz bu prototipte yoktur. Bunlar sonraki geliştirme aşamalarında eklenecektir.

## GitHub'a yükleme
ZIP'i açın. İçindeki `Emniyet_Yazi_Asistani` klasörünün içeriğini (klasörün kendisini değil) GitHub deposunun kök dizinine, alt klasörleri koruyarak yükleyin.

Depo kökünde `app` klasörü, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` ve `codemagic.yaml` görünmelidir.

## Codemagic
Workflow, Codemagic makinesinde bulunan Gradle komutunu kullanarak `assembleDebug` çalıştırır.
Beklenen APK: `app/build/outputs/apk/debug/app-debug.apk`
