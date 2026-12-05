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

    public static final String BASE_URL =
        "http://localhost:8080";

    private static final int HEALTH_TIMEOUT = 3;
    private static final int REQUEST_TIMEOUT = 8;

    private final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private volatile boolean closed;

    public void health(
        ServiceCallback<JsonValue> callback
    ) {
        send(
            "/api/health",
            null,
            HEALTH_TIMEOUT,
            callback
        );
    }

    public void get(
        String path,
        ServiceCallback<JsonValue> callback
    ) {
        send(
            path,
            null,
            REQUEST_TIMEOUT,
            callback
        );
    }

    public void post(
        String path,
        JsonValue body,
        ServiceCallback<JsonValue> callback
    ) {
        send(
            path,
            body,
            REQUEST_TIMEOUT,
            callback
        );
    }

    private void send(
        String path,
        JsonValue body,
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
                    .timeout(Duration.ofSeconds(timeout))
                    .header("Accept", "application/json");

            if (body == null) {
                builder.GET();
            } else {
                builder.header(
                    "Content-Type",
                    "application/json"
                );

                builder.POST(
                    HttpRequest.BodyPublishers.ofString(
                        body.toJson(JsonWriter.OutputType.json)
                    )
                );
            }

            client.sendAsync(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofString()
                )
                .orTimeout(timeout, TimeUnit.SECONDS)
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

                        handleResponse(response, callback);
                    });
                });

        } catch (RuntimeException exception) {

            callback.complete(
                null,
                "Gagal membuat request ke server."
            );
        }
    }

    private void handleResponse(
        HttpResponse<String> response,
        ServiceCallback<JsonValue> callback
    ) {

        JsonValue result = null;
        String error = null;

        int status = response.statusCode();

        try {

            JsonValue json =
                new JsonReader().parse(response.body());

            if (status >= 200 && status < 300) {

                result = json;

            } else {

                error = json.getString(
                    "error",
                    "HTTP Error " + status
                );
            }

        } catch (RuntimeException exception) {

            error = "Respons server tidak valid (HTTP "
                + status + ").";
        }

        callback.complete(result, error);
    }

    public void close() {
        closed = true;
    }
}
