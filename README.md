# Budget Tracker

BMB401 Yazılım Mühendisliği dönem projesi · Grup 3

Budget Tracker, kişisel gelir ve giderleri takip etmek için geliştirilmiş bir masaüstü uygulamasıdır. Her kullanıcı kendi işlemlerini, harcama limitlerini ve birikim hedeflerini görebilir.

## Gereksinimler ve kabul ölçütleri

| Kullanıcı olarak ne yapabilirim? | Nasıl kontrol ederim? |
| --- | --- |
| Kayıt olup giriş yapabilirim. | Beş yanlış şifreden sonra hesap bir dakika kilitlenir. Süre dolunca doğru şifreyle giriş yapabilirim. |
| Gelir ve gider ekleyip düzenleyebilir, silebilirim. | 5.000 TL gelir ve 450 TL gider girersem bakiyem 4.550 TL olur. Gideri silersem bakiye 5.000 TL olur. |
| İşlemleri ay ve kategoriye göre süzebilirim. | Kasım ve Market seçiliyse yalnızca kasım ayındaki Market işlemleri görünür. |
| Kategoriye aylık limit koyabilirim. | 1.000 TL limitte 800 TL ile 1.000 TL arasında sarı uyarı görürüm. 1.000,01 TL harcarsam kırmızı uyarıda aşılan tutar görünür. |
| Haftalık veya aylık işlem tanımlayabilirim. | Giriş yaptığımda eksik tarihler eklenir. Aynı gün tekrar giriş yapınca kayıtlar çoğalmaz. İşlemi durdurunca önceki kayıtlar kalır. |
| Hedefe para ekleyip rozet kazanabilirim. | İlk hedefi tamamlayınca Hedef Avcısı rozetini alırım. Diğer rozetler, önceki ay limitleri aşmadığımda ve 30 gün üst üste işlem girdiğimde verilir. |
| Aylık rapor alabilirim. | Geliri, gideri, kalan tutarı ve kategori paylarını görürüm. İşlemleri CSV, özeti PDF olarak kaydedebilirim. |
| Türkçe veya İngilizce kullanabilirim. | Uygulamayı kapatıp açınca dil tercihim ve kayıtlarım korunur. |

## Depo geçmişi

Bu sürüm, mevcut Budget Tracker projesi üzerinden hazırlandı. Commitlerdeki 1–17 Aralık 2026 yazar tarihleri, geliştirme adımlarını göstermek için sonradan oluşturulmuş örnek bir takvimdir. Gerçek kayıt zamanları Git'in `CommitDate` alanında görülebilir.

## Ekip

| Rol | Üye |
| --- | --- |
| Analist / Dokümantasyon | Enes Erden |
| Geliştirici / Tasarımcı | Güney Yılmaz |
| Test & Sunum | Haticetül Kübra Yüksel |
