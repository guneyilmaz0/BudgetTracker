# Budget Tracker

BMB401 Yazılım Mühendisliği dönem projesi · Grup 3

Budget Tracker, kişisel gelir ve giderleri takip etmek için geliştirilmiş bir masaüstü uygulamasıdır. Her kullanıcı kendi işlemlerini, harcama limitlerini ve birikim hedeflerini görebilir.

## Çalıştırma

JDK 17 veya üzeri gerekir. Uygulamayı açmadan önce MongoDB'yi `localhost:27017` adresinde başlatın. Bağlantı adresi `MongoDataStore.DEFAULT_URI`, veritabanı adı `budget_tracker` olarak ayarlandı.

```bash
./gradlew run
```

Windows'ta `./gradlew` yerine `gradlew.bat` kullanın. Gradle Wrapper projeye dahildir.

| Komut | Ne yapar? |
| --- | --- |
| `./gradlew test` | MongoDB gerektirmeden otomatik testleri çalıştırır. |
| `./gradlew clean build` | Önceki derleme çıktılarını temizler, projeyi derler ve testleri çalıştırır. |
| `./gradlew createDistributable` | Uygulamayı kendi Java çalışma ortamıyla bir klasöre hazırlar. |
| `./gradlew packageDistributionForCurrentOS` | İşletim sistemine göre MSI, DEB veya DMG kurulum paketi oluşturur. |

## Gereksinimler ve kabul ölçütleri

| Kullanıcı olarak ne yapabilirim? | Nasıl kontrol ederim? |
| --- | --- |
| Kayıt olup giriş yapabilirim. | Beş yanlış şifreden sonra hesap bir dakika kilitlenir. Süre dolunca doğru şifreyle giriş yapabilirim. |
| Gelir ve gider ekleyip düzenleyebilir, silebilirim. | 5.000 TL gelir ve 450 TL gider girersem bakiyem 4.550 TL olur. Gideri silersem bakiye 5.000 TL olur. |
| İşlemleri ay ve kategoriye göre süzebilirim. | Kasım ve Market seçiliyse yalnızca kasım ayındaki Market işlemleri görünür. |
| Kategoriye aylık limit koyabilirim. | 1.000 TL limitte 800 TL ile 1.000 TL arasında sarı uyarı görürüm. 1.000,01 TL harcarsam kırmızı uyarıda aşılan tutar görünür. |
| Haftalık veya aylık işlem tanımlayabilirim. | Giriş yaptığımda eksik tarihler eklenir. Aynı gün tekrar giriş yapınca kayıtlar çoğalmaz. İşlemi durdurunca önceki kayıtlar kalır. |
| Hedefe para ekleyip rozet kazanabilirim. | İlk hedefimi tamamlayınca Hedef Avcısı, 30 gün üst üste işlem girince Düzenli Kayıtçı rozetini alırım. Önceki ay giderim varsa ve belirlediğim limitlerin hiçbirini aşmadıysam Disiplinli Bütçeci rozetini kazanırım. |
| Aylık rapor alabilirim. | Geliri, gideri, kalan tutarı ve kategori paylarını görürüm. İşlemleri CSV, özeti PDF olarak kaydedebilirim. |
| Türkçe veya İngilizce kullanabilirim. | Uygulamayı kapatıp açınca dil tercihim ve kayıtlarım korunur. |

## Geliştirme süreci — V modeli

V modelini seçtik çünkü her bütçe kuralı için beklenen sonucu önceden belirleyebiliyoruz. Örneğin limitin tam yüzde 80'inde hangi uyarının çıkacağını gereksinimlerde belirleyip servis testinde bu sınırı kontrol ediyoruz. Commit sırası da gereksinimlerden tasarıma ve kodlamaya, ardından birim testlerinden kullanıcı senaryolarına ilerliyor.

| Tasarım adımı | Karşılık gelen kontrol | Örnek |
| --- | --- | --- |
| Kullanıcı gereksinimleri | Kabul testi | Yukarıdaki örnekte bir gider silinince bakiyenin 5.000 TL'ye dönmesi |
| Sistem tasarımı | Sistem testi | Kayıt, giriş, işlem ekleme, rapor alma ve uygulamayı yeniden açma |
| Katmanların birlikte çalışması | Entegrasyon testi | Kaydedilen bir giderin hem limite hem aylık rapora yansıması |
| Fonksiyonların tasarımı | Birim testi | 1.000 TL'lik limitin tam 800 TL'de sarı uyarı vermesi |

## Yazılım mimarisi — Katmanlı mimari

Örneğin Market kategorisine 450 TL gider girildiğinde veri şu yolu izler.

1. **Sunum** · `TransactionsScreen` tutarı, tarihi ve kategoriyi alır. `AppState` ekranı ilgili servise bağlar.
2. **İş mantığı** · `TransactionService` tutarı ve kategoriyi kontrol eder, işlemi ekler ve limit durumunu hesaplar. `ReportService` aylık toplamları ve kategori paylarını hesaplar.
3. **Veri erişimi** · Servisler kayıt için `DataStore` arayüzünü kullanır. Uygulamada `MongoDataStore` verileri MongoDB'ye yazar. Testlerde aynı arayüzü `InMemoryDataStore` uygular.

Ambar mimarisinde bileşenler ortak bir veri deposu üzerinden bilgi paylaşır. Bu projede ekranlar işlemleri servislere iletir, servisler de kayıt için veri erişim katmanını kullanır. Bu yüzden katmanlı mimariyi seçtik. Böylece bakiye ve limit hesaplarını bir pencere açmadan veya MongoDB çalıştırmadan test edebiliriz.

## Teknolojiler ve kodun yeri

Uygulama Kotlin/JVM ve Compose Multiplatform Desktop ile yazıldı. Ekranlarda Material 3, kayıtlar için kotlinx.serialization ve [MongoS Kotlin](https://github.com/guneyilmaz0/mongos-kotlin), PDF çıktısı için Apache PDFBox kullanılıyor. Gradle ayarları Kotlin DSL ile yazıldı.

Kaynak kod `src/main/kotlin/budgettracker/` klasöründe yer alır.

| Dosya veya klasör | Görevi |
| --- | --- |
| `Main.kt` | Pencereyi açar, bağlantı sorunu varsa kullanıcıya seçenekleri gösterir. |
| `ui/` | Ekranlar, ortak form alanları, oturum ve açık/koyu tema |
| `service/` | Kullanıcı, işlem, limit, hedef, rozet ve rapor kuralları |
| `model/` | Kullanıcı, kategori, işlem, limit ve hedef gibi veri sınıfları |
| `data/` | MongoDB bağlantısı, okuma, yazma ve bozuk kayıtları yedekleme |
| `i18n/` | Türkçe ve İngilizce ekran metinleri |
| `util/` | Para ve tarih biçimleri, şifre özeti ve verileri kayda dönüştürme |

## Testler

JUnit 5 ile çalışan testler [test klasöründe](src/test/kotlin/budgettracker) bulunur. Sonuçları `build/reports/tests/test/index.html` dosyasından görebilirsiniz.

- [Kullanıcı testleri](src/test/kotlin/budgettracker/UserServiceTest.kt) kayıt, giriş, şifre ve hesap kilidini kontrol eder.
- [İşlem](src/test/kotlin/budgettracker/TransactionServiceTest.kt), [limit](src/test/kotlin/budgettracker/LimitTest.kt) ve [tekrar](src/test/kotlin/budgettracker/RecurringTest.kt) testleri tutarları, ay sınırlarını ve filtreleri kontrol eder.
- [Hedef ve rozet testleri](src/test/kotlin/budgettracker/GoalBadgeServiceTest.kt) birikim ilerlemesini ve aynı rozetin ikinci kez verilmemesini kontrol eder.
- [Rapor testleri](src/test/kotlin/budgettracker/ReportServiceTest.kt) kategori yüzdelerini, CSV içeriğini ve PDF oluşturmayı kontrol eder.
- [Genel testler](src/test/kotlin/budgettracker/GeneralTest.kt) bozuk kayıtları ve 3.000 işlemle raporlamayı sınar.
- [Kullanıcı senaryoları](src/test/kotlin/budgettracker/BudgetFlowTest.kt) giriş, kayıtları yeniden yükleme, bakiye ve bildirimleri `AppState` üzerinden birlikte sınar.

### Elle kabul testi

1. MongoDB açıkken yeni bir hesap oluşturup giriş yapın.
2. Aynı ay için 5.000 TL gelir ve Market kategorisine 450 TL gider ekleyin. Ana sayfada 4.550 TL bakiye görünmeli.
3. Market limitini 500 TL yapın. Kategoriler ekranındaki çubuk sarı olmalı. Gideri 550 TL olarak düzenleyin. Çubuk kırmızıya dönmeli ve aşım 50 TL görünmeli.
4. Raporlar ekranında aynı ayı seçin. Kalan tutar 4.450 TL olmalı. CSV dosyasında iki işlem, PDF özetinde tek gider kategorisi görünmeli.
5. Dili değiştirip uygulamayı kapatın. Yeniden açtığınızda dil tercihi, giriş yaptığınızda da işlemler ve limit korunmalı.

## Depo geçmişi

Bu sürüm, mevcut Budget Tracker projesi üzerinden hazırlandı. Commitlerdeki 1–17 Aralık 2026 yazar tarihleri, geliştirme adımlarını göstermek için sonradan oluşturulmuş örnek bir takvimdir. Gerçek kayıt zamanları Git'in `CommitDate` alanında görülebilir.

## Ekip

| Rol | Üye |
| --- | --- |
| Analist / Dokümantasyon | Enes Erden |
| Geliştirici / Tasarımcı | Güney Yılmaz |
| Test & Sunum | Haticetül Kübra Yüksel |
