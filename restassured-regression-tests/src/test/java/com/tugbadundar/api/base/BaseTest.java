package com.tugbadundar.api.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.DecoderConfig;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

import static org.hamcrest.Matchers.lessThan;

/**
 * Tüm test sınıflarının ortak ayarlarını tutan temel sınıf.
 * Base URL, ortak header'lar, karakter seti ve maksimum yanıt süresi tek bir yerden yönetilir.
 */
public abstract class BaseTest {

    protected static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    /** Bir isteğin kabul edilebilir en uzun yanıt süresi (milisaniye). */
    protected static final long MAX_RESPONSE_TIME_MS = 3000L;

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification responseTimeSpec;

    @BeforeAll
    static void setUpSpecifications() {
        // Türkçe karakterlerin (ı, ğ, ş, İ ...) bozulmaması için UTF-8 kullan
        RestAssuredConfig utf8Config = RestAssuredConfig.config()
                .encoderConfig(EncoderConfig.encoderConfig().defaultContentCharset("UTF-8"))
                .decoderConfig(DecoderConfig.decoderConfig().defaultContentCharset("UTF-8"));

        requestSpec = new RequestSpecBuilder()
                .setConfig(utf8Config)
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();

        // Her yanıt için geçerli olan ortak kontrol: yanıt süresi
        responseTimeSpec = new ResponseSpecBuilder()
                .expectResponseTime(lessThan(MAX_RESPONSE_TIME_MS))
                .build();

        RestAssured.useRelaxedHTTPSValidation();
    }
}
