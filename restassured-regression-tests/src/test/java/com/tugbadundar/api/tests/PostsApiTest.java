package com.tugbadundar.api.tests;

import com.tugbadundar.api.base.BaseTest;
import com.tugbadundar.api.model.Post;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * JSONPlaceholder /posts servisi için otomatik regresyon testleri.
 * Her testte üç temel kontrol yapılır:
 *   1) HTTP status code
 *   2) Response body içindeki beklenen değerler
 *   3) Yanıt süresi (MAX_RESPONSE_TIME_MS altında)
 */
@DisplayName("Posts API regresyon testleri")
class PostsApiTest extends BaseTest {

    // ---------------------------------------------------------------- GET

    @Test
    @Tag("smoke")
    @DisplayName("GET /posts/1 -> 200, doğru alanlar ve süre kontrolü")
    void getSinglePost_shouldReturnExpectedPost() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts/{id}", 1)
        .then()
                .statusCode(200)                                   // status code
                .body("id", equalTo(1))                            // body değerleri
                .body("userId", equalTo(1))
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()))
                .time(lessThan(MAX_RESPONSE_TIME_MS))              // yanıt süresi
                .spec(responseTimeSpec);
    }

    @Test
    @DisplayName("GET /posts/1 -> yanıt JSON şemasına uygun olmalı")
    void getSinglePost_shouldMatchJsonSchema() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts/1")
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("GET /posts?userId=1 -> sadece 1 numaralı kullanıcının 10 gönderisi gelmeli")
    void getPostsByUser_shouldReturnOnlyThatUsersPosts() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 1)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .body("size()", equalTo(10))
                .body("userId", everyItem(equalTo(1)))
                .body("id", everyItem(allOf(greaterThanOrEqualTo(1), lessThanOrEqualTo(10))))
                .spec(responseTimeSpec);
    }

    @Test
    @DisplayName("GET /posts -> 100 gönderi dönmeli ve Content-Type JSON olmalı")
    void getAllPosts_shouldReturn100Items() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .contentType(containsString("application/json"))
                .body("$", hasSize(100))
                .spec(responseTimeSpec);
    }

    @ParameterizedTest(name = "GET /posts/{0} -> 200 ve id={0}")
    @ValueSource(ints = {1, 25, 50, 100})
    @DisplayName("Farklı id değerleri için gönderi getirilebilmeli")
    void getPost_withDifferentIds_shouldReturnMatchingId(int id) {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts/{id}", id)
        .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .spec(responseTimeSpec);
    }

    @Test
    @DisplayName("GET /posts?userId=9999 (negatif senaryo) -> 200 ve boş liste dönmeli")
    void getPostsOfNonExistingUser_shouldReturnEmptyList() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 9999)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .body("size()", equalTo(0))
                .spec(responseTimeSpec);
    }

    // --------------------------------------------------------------- POST

    @Test
    @Tag("smoke")
    @DisplayName("POST /posts (request body ile) -> 201 ve gönderilen veri yanıtta dönmeli")
    void createPost_shouldReturn201AndEchoRequestBody() {
        Post newPost = new Post(1, "Yazılım Test Mühendisliği", "Rest Assured ile regresyon testi");

        given()
                .spec(requestSpec)
                .body(newPost)                                     // JSON request body
        .when()
                .post("/posts")
        .then()
                .statusCode(201)                                   // status code
                .body("id", equalTo(101))                          // body değerleri
                .body("userId", equalTo(1))
                .body("title", equalTo(newPost.getTitle()))
                .body("body", equalTo(newPost.getBody()))
                .time(lessThan(MAX_RESPONSE_TIME_MS))              // yanıt süresi
                .spec(responseTimeSpec);
    }

    @Test
    @DisplayName("POST /posts -> yanıt Post nesnesine deserialize edilebilmeli")
    void createPost_shouldDeserializeResponseToPojo() {
        Post newPost = new Post(7, "Başlık", "İçerik");

        Post created = given()
                .spec(requestSpec)
                .body(newPost)
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .extract().as(Post.class);

        assertThat(created.getId(), notNullValue());
        assertThat(created.getUserId(), equalTo(7));
        assertThat(created.getTitle(), equalTo("Başlık"));
        assertThat(created.getBody(), equalTo("İçerik"));
    }

    @Test
    @DisplayName("POST /posts -> yanıt süresi sınırın altında olmalı (extract ile)")
    void createPost_responseTimeShouldBeBelowThreshold() {
        Response response = given()
                .spec(requestSpec)
                .body(new Post(1, "Süre testi", "Performans kontrolü"))
        .when()
                .post("/posts");

        assertThat(response.statusCode(), equalTo(201));
        assertThat("Yanıt süresi (ms)", response.time(), lessThan(MAX_RESPONSE_TIME_MS));
    }
}
