# CaloSnap 🍽️

Yemek fotoğrafından **kalori ve makro besin tahmini** yapan Android uygulaması. Fotoğraf, Firebase AI Logic üzerinden Gemini modeline gönderilir. Model yapılandırılmış JSON döndürür: yemek adı, kalori, protein / karbonhidrat / yağ, sağlık skoru ve tespit edilen malzemeler.

## ✨ Özellikler
- 📸 Fotoğraftan yemek analizi (Gemini, JSON şemasıyla yapılandırılmış çıktı)
- 🧩 Model cevabı ayrıştırma (`ai/FoodAnalysisParser.kt`): boş veya JSON olmayan cevapta anlaşılır hata verilir, Markdown kod bloğu (`` ```json ``) içindeki cevap da okunur, `null` alanlar `"null"` metni yerine varsayılan değeri alır, ondalıklı kalori yuvarlanır
- ✅ Model çıktısı doğrulama (`ai/FoodAnalysisValidator.kt`): negatif/aşırı değerler sınırlanır, bilinmeyen öğün tipi `LUNCH` olur, kalori makrolarla (4·P + 4·K + 9·Y) tutarsızsa loglanır
- ✍️ Manuel öğün ekleme; girişler doğrulanır (`util/ManualMealInput.kt`): virgüllü ondalık (12,5) kabul edilir, negatif/geçersiz/aşırı değerlerde alan hata gösterir ve kaydet butonu pasif olur, kalori boş bırakılırsa makrolardan hesaplanır
- 📊 Günlük panel: toplam kalori, makro dağılımı, tarihe göre gezinme; gün değiştirme bugünden ileri gitmez ve "sonraki gün" butonu bugünde pasif olur (`util/DayNavigator.kt`)
- 📅 7 günlük özet mantığı (`util/WeeklySummary.kt`): seçilen günle biten haftada kayıtlı gün sayısı, yalnızca kayıtlı günler üzerinden ortalama kalori ve makrolar (boş gün 0 kcal sayılmaz) ve kalori hedefinin ±%10 içinde / üstünde / altında kalan gün sayıları; JVM testleriyle doğrulanır, panele bağlanması sonraki adım
- 🔥 Kayıt serisi mantığı (`util/LoggingStreak.kt`): bugünle biten ardışık kayıtlı gün sayısı (bugün henüz öğün yoksa dünkü seri korunur) ve en uzun seri; geçersiz ve gelecek tarihler yok sayılır; JVM testleriyle doğrulanır, panele bağlanması sonraki adım
- 🎯 Kişisel kalori ve makro hedefleri; makro hedefleri (4·P + 4·K + 9·Y) kalori hedefinden %10'dan fazla saparsa hedef ekranında uyarı gösterilir (`util/NutritionGoals.kt`); hedefler `firestore.rules` ile aynı aralıklarda doğrulanır (kalori 500–10000, protein/yağ 0–1000 g, karbonhidrat 0–2000 g), geçersiz veya boş alan varsa kaydet butonu devre dışı kalır; uygulama açılışındaki profil senkronizasyonu yalnızca e-posta / ad alanlarını günceller, kayıtlı hedefleri varsayılanlara sıfırlamaz (`util/ProfileFields.kt`)
- 🔐 Kullanıcı girişi ve Firestore'da öğün kaydı
- 🛡️ Firebase App Check (istemcide API anahtarı tutulmaz)

## 🛠 Teknolojiler
| Katman | Araç |
|---|---|
| Dil / UI | Kotlin, Jetpack Compose, Material 3 |
| Mimari | ViewModel + Repository |
| AI | Firebase AI Logic (Gemini) |
| Veri | Cloud Firestore, Room |
| Diğer | Navigation Compose, Coil |

## 📁 Yapı
```
app/src/main/java/com/example/
├── ai/            # CalorieAiService: Gemini ile fotoğraf analizi; FoodAnalysisParser / FoodAnalysisValidator: cevap ayrıştırma ve doğrulama
├── data/          # modeller ve repository'ler (öğün, kullanıcı)
├── ui/            # ekranlar, ViewModel'ler ve dialoglar
└── util/          # App Check, Firestore hata yönetimi, hedef tutarlılık kontrolü, günlük özet (DailySummary), 7 günlük özet (WeeklySummary), kayıt serisi (LoggingStreak), gün gezinme (DayNavigator), manuel giriş doğrulama, profil alanları (ProfileFields)
```

## 🚀 Çalıştırma
1. Firebase'de bir proje oluştur; **Authentication**, **Firestore**, **AI Logic** ve **App Check**'i aç.
2. `google-services.json` dosyasını indirip `app/` klasörüne koy.
3. Projeyi Android Studio'da aç ve çalıştır (minSdk 24).

## 🧪 Testler
```bash
gradle testDebugUnitTest   # JVM birim testleri (repoda gradlew yok; Android Studio da çalıştırabilir) (ör. FoodAnalysisParserTest [Robolectric], FoodAnalysisValidatorTest, NutritionGoalsTest, DailySummaryTest, WeeklySummaryTest, LoggingStreakTest, ManualMealInputTest, DayNavigatorTest, ProfileFieldsTest)
gradle testDebugUnitTest -PskipEmulatorTests   # Firestore emülatörü gerektiren *RuleTest testlerini atla
```

GitHub Actions (`.github/workflows/test.yml`) her push ve pull request'te JDK 21 (Robolectric, SDK 36 için Java 21 ister) ve Gradle 9.3.1 ile `gradle testDebugUnitTest -PskipEmulatorTests` çalıştırır. Gerçek `google-services.json` repoda olmadığı için CI, sahte değerli (gerçek proje ya da anahtar içermeyen) bir yer tutucu dosya yazar; `R.string.default_web_client_id` bu dosyadan üretilir. API anahtarı gerekmez.

> Not: Kalori değerleri model tahminidir, tıbbi tavsiye değildir.
