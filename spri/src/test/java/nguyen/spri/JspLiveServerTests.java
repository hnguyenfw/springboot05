package nguyen.spri;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class JspLiveServerTests {

    @LocalServerPort
    private int port;

    @Test
    void jspViewsAndSiteMeshDecoratorsRenderOnEmbeddedTomcat() throws Exception {
        CookieManager cookieManager = new CookieManager();
        HttpClient client = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        String baseUrl = "http://localhost:" + port;

        // Excluded paths (/login, /register) render without SiteMesh web/admin chrome
        HttpResponse<String> loginPage = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/login")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(loginPage.statusCode()).isEqualTo(200);
        assertThat(loginPage.body()).contains("Đăng nhập");
        assertThat(loginPage.body()).doesNotContain("SiteMesh 3");

        HttpResponse<String> registerPage = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/register")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(registerPage.statusCode()).isEqualTo(200);
        assertThat(registerPage.body()).contains("Đăng ký tài khoản");
        assertThat(registerPage.body()).doesNotContain("SiteMesh 3");

        // Public web home is decorated by web.jsp
        HttpResponse<String> homePage = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(homePage.statusCode()).isEqualTo(200);
        assertThat(homePage.body()).contains("Trang chủ hệ thống");
        assertThat(homePage.body()).contains("Spri Shop");
        assertThat(homePage.body()).contains("SiteMesh 3");

        // Login as seeded admin
        String formBody = "username=" + URLEncoder.encode("admin", StandardCharsets.UTF_8)
                + "&password=" + URLEncoder.encode("admin123", StandardCharsets.UTF_8);
        HttpResponse<String> afterLogin = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/login"))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(formBody))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(afterLogin.statusCode()).isEqualTo(200);
        assertThat(afterLogin.body()).contains("Quản lý Category");
        assertThat(afterLogin.body()).contains("Admin Panel");
        assertThat(afterLogin.body()).contains("SiteMesh 3");

        // All admin pages are decorated by admin.jsp
        for (String path : new String[]{
                "/admin/home",
                "/admin/categories/searchpaginated",
                "/admin/categories/add",
                "/admin/users",
                "/admin/users/add"}) {
            HttpResponse<String> resp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(resp.statusCode()).as("GET %s", path).isEqualTo(200);
            assertThat(resp.body()).contains("Admin Panel");
            assertThat(resp.body()).contains("SiteMesh 3");
            assertThat(resp.body()).doesNotContain("Whitelabel Error Page");
        }
    }
}
