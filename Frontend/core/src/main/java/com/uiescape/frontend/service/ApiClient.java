
package com.uiescape.frontend.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static final String DEFAULT_BASE_URL =
        "https://project-oop-production.up.railway.app";

    public static final String BASE_URL =
        resolveBaseUrl();

    public static final String SESSION_ERROR =
        "Sesi tidak valid. Silakan logout dan login kembali.";

    private static final int HEALTH_TIMEOUT = 60;
    private static final int REQUEST_TIMEOUT = 20;

    private final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private volatile boolean closed;

    // =========================
    // SERVER CONFIGURATION
    // =========================

    private static String resolveBaseUrl() {

        String url =
            System.getProperty("uiescape.api.url");

        if (url == null || url.isBlank()) {

            url = System.getenv("UI_ESCAPE_API_URL");
        }

        if (url == null || url.isBlank()) {

            url = DEFAULT_BASE_URL;
        }

        return url.trim().replaceAll("/+$", "");
    }

    // =========================
    // HEALTH CHECK
    // =========================

    public void health(
        ServiceCallback<JsonValue> callback
    ) {

        send(
            "/api/health",
            null,
            null,
            HEALTH_TIMEOUT,
            callback
        );
    }

    // =========================
    // GET REQUEST
    // =========================

    public void get(
        String path,
        ServiceCallback<JsonValue> callback
    ) {

        get(path, null, callback);
    }

    public void get(
        String path,
        String token,
        ServiceCallback<JsonValue> callback
    ) {

        send(
            path,
            null,
            token,
            REQUEST_TIMEOUT,
            callback
        );
    }

    // =========================
    // POST REQUEST
    // =========================

    public void post(
        String path,
        JsonValue body,
        ServiceCallback<JsonValue> callback
    ) {

        post(path, body, null, callback);
    }

    public void post(
        String path,
        JsonValue body,
        String token,
        ServiceCallback<JsonValue> callback
    ) {

        send(
            path,
            body,
            token,
            REQUEST_TIMEOUT,
            callback
        );
    }

    // =========================
    // LOGOUT
    // =========================

    public void logout(String token) {

        if (token == null || token.isBlank()) {

            return;
        }

        JsonValue body =
            new JsonValue(JsonValue.ValueType.object);

        post(
            "/api/logout",
            body,
            token,
            (json, error) -> {
                // Local logout must not depend
                // on network availability.
            }
        );
    }

    // =========================
    // HTTP REQUEST
    // =========================

    private void send(
        String path,
        JsonValue body,
        String token,
        int timeout,
        ServiceCallback<JsonValue> callback
    ) {

        if (closed) {

            return;
        }

        try {

            HttpRequest.Builder builder =
                HttpRequest.newBuilder()

                    .uri(URI.create(BASE_URL + path))

                    .timeout(
                        Duration.ofSeconds(timeout)
                    )

                    .header(
                        "Accept",
                        "application/json"
                    );

            boolean authenticated =
                token != null && !token.isBlank();

            if (authenticated) {

                builder.header(
                    "Authorization",
                    "Bearer " + token
                );
            }

            if (body == null) {

                builder.GET();

            } else {

                builder.header(
                    "Content-Type",
                    "application/json"
                );

                builder.POST(
                    HttpRequest.BodyPublishers.ofString(
                        body.toJson(
                            JsonWriter.OutputType.json
                        )
                    )
                );
            }

            client.sendAsync(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofString()
                )

                .orTimeout(
                    timeout,
                    TimeUnit.SECONDS
                )

                .whenComplete((response, failure) -> {

                    if (closed) {

                        return;
                    }

                    Gdx.app.postRunnable(() -> {

                        if (closed) {

                            return;
                        }

                        if (failure != null) {

                            callback.complete(
                                null,
                                "Server tidak dapat dihubungi."
                            );

                            return;
                        }

                        handleResponse(
                            response,
                            authenticated,
                            callback
                        );
                    });
                });

        } catch (RuntimeException exception) {

            callback.complete(
                null,
                "Gagal membuat request ke server."
            );
        }
    }

    // =========================
    // RESPONSE HANDLER
    // =========================

    private void handleResponse(
        HttpResponse<String> response,
        boolean authenticated,
        ServiceCallback<JsonValue> callback
    ) {

        int status = response.statusCode();

        if (authenticated
            && (status == 401 || status == 403)) {

            callback.complete(
                null,
                SESSION_ERROR
            );

            return;
        }

        JsonValue result = null;
        String error = null;

        try {

            JsonValue json =
                new JsonReader().parse(
                    response.body()
                );

            if (status >= 200 && status < 300) {

                result = json;

            } else {

                error = json.getString(
                    "error",
                    "HTTP Error " + status
                );
            }

        } catch (RuntimeException exception) {

            error =
                "Respons server tidak valid (HTTP "
                    + status
                    + ").";
        }

        callback.complete(result, error);
    }

    // =========================
    // CLEANUP
    // =========================

    public void close() {

        closed = true;
    }
}
