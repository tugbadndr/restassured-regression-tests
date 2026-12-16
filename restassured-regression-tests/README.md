# REST Assured ile API Otomatik Regresyon Testi

**Ders:** Yazılım Test Mühendisliği  
**Öğretim Üyesi:** Abdurrahman Akın  
**Öğrenci:** Tuğba Dündar – 24104007 (Bilişim Sistemleri ve Teknolojileri, 3. sınıf)

Bu proje, herkese açık örnek servis olan [JSONPlaceholder](https://jsonplaceholder.typicode.com)
üzerinde **Java + Maven + JUnit 5 + REST Assured** ile yazılmış otomatik regresyon testlerini içerir.

## Ödev gereksinimlerinin karşılanması

| Gereksinim | Karşılığı |
|---|---|
| Status code kontrolü | Tüm testlerde `.statusCode(...)` (200, 201, 404) |
| Response body kontrolü | `.body("id", equalTo(1))`, `hasSize`, `everyItem` vb. + JSON Schema doğrulaması |
| X süre altında yanıt | `.time(lessThan(3000L))` ve ortak `responseTimeSpec` |
| GET örneği | `GET /posts/1`, `GET /posts?userId=1`, `GET /posts` |
| POST örneği (request body'li) | `POST /posts` – JSON body, POJO (`Post`) ile |
| Güzel kod pratikleri | Base class, Request/Response spec, POJO model, parametrik test, negatif test, JSON Schema, `@Tag`, CI |

## Proje yapısı

```
├── pom.xml
├── .github/workflows/ci.yml          # GitHub Actions ile otomatik çalıştırma
├── docs/                             # Sunum dosyası
└── src/test
    ├── java/com/tugbadundar/api
    │   ├── base/BaseTest.java        # Ortak ayarlar (base URL, spec'ler, max süre)
    │   ├── model/Post.java           # Request/response modeli (POJO)
    │   └── tests/PostsApiTest.java   # Test senaryoları
    └── resources/schemas/post-schema.json
```

## Çalıştırma

Gereksinimler: **JDK 17+** ve **Maven 3.8+** (internet bağlantısı gerekir).

```bash
# Tüm testler
mvn clean test

# Sadece smoke testleri
mvn clean test -Dgroups=smoke
```

Test raporları `target/surefire-reports/` klasöründe oluşur.

## Test senaryoları

| # | Metot | Endpoint | Beklenen |
|---|---|---|---|
| 1 | GET | `/posts/1` | 200, id=1, userId=1, title/body dolu, süre < 3 sn |
| 2 | GET | `/posts/1` | JSON şemaya uygun |
| 3 | GET | `/posts?userId=1` | 200, 10 kayıt, hepsi userId=1 |
| 4 | GET | `/posts` | 200, 100 kayıt, Content-Type JSON |
| 5 | GET | `/posts/{1,25,50,100}` | Parametrik: 200, id eşleşir |
| 6 | GET | `/posts?userId=9999` | 200, boş liste (negatif senaryo) |
| 7 | POST | `/posts` | 201, id=101, gönderilen alanlar geri döner |
| 8 | POST | `/posts` | Yanıt `Post` nesnesine dönüştürülür |
| 9 | POST | `/posts` | Süre < 3 sn |

> Not: JSONPlaceholder gerçek veri kaydetmez; POST isteği simüle edilir ve her zaman `id: 101` döner.
