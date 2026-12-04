package io.github.jossegonnza.pase.support;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import io.github.jossegonnza.pase.tenancy.TenantScope;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.servlet.http.Cookie;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class ApiTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    private TenantScope tenantScope;

    @BeforeEach
    void cleanDatabase() {
        TestDatabase.clean(jdbc);
    }

    protected long insertRestaurant(String name, String slug, String vatRate, String targetFoodCost) {
        return TestDatabase.insertRestaurant(jdbc, name, slug, vatRate, targetFoodCost);
    }

    protected void insertUser(long restaurantId, String email, String password) {
        TestDatabase.insertUser(jdbc, restaurantId, email, password, true);
    }

    private static final AtomicInteger CLIENTS = new AtomicInteger();

    protected static RequestPostProcessor from(String address) {
        return request -> {
            request.setRemoteAddr(address);
            return request;
        };
    }

    protected MockHttpServletRequestBuilder login(String email, String password) throws Exception {
        Cookie token = mvc.perform(get("/api/auth/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return post("/api/auth/login")
                .cookie(token)
                .header("X-XSRF-TOKEN", token.getValue())
                .param("username", email)
                .param("password", password)
                .with(from(anotherClient()));
    }

    private static String anotherClient() {
        int client = CLIENTS.incrementAndGet();
        return "10.0." + client / 256 + "." + client % 256;
    }

    protected MockHttpSession signIn(String email, String password) throws Exception {
        return (MockHttpSession) mvc.perform(login(email, password)).andReturn().getRequest().getSession();
    }

    protected RequestPostProcessor signedIn(String email, String password) throws Exception {
        MockHttpSession session = signIn(email, password);
        Cookie token = mvc.perform(get("/api/auth/csrf").session(session))
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        return request -> {
            request.setSession(session);
            request.setCookies(token);
            request.addHeader("X-XSRF-TOKEN", token.getValue());
            return request;
        };
    }

    protected <T> T inRestaurant(long restaurantId, Supplier<T> work) {
        return tenantScope.inRestaurant(restaurantId, work);
    }
}
