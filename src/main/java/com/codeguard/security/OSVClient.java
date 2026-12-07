package com.codeguard.security;

import com.codeguard.model.DependencyVulnerability;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Client for Open Source Vulnerabilities (OSV) API with built-in offline advisory database.
 */
public class OSVClient {

    private static final Logger LOGGER = Logger.getLogger(OSVClient.class.getName());
    private static final String OSV_ENDPOINT = "https://api.osv.dev/v1/query";

    private final HttpClient httpClient;
    private final Gson gson;

    // Curated offline CVE advisory cache for common Java libraries
    private static final Map<String, List<OfflineAdvisory>> OFFLINE_DB = new HashMap<>();

    public static class OfflineAdvisory {
        final String cve;
        final String severity;
        final double cvss;
        final String desc;
        final String affectedRange;
        final String recommended;

        public OfflineAdvisory(String cve, String severity, double cvss, String desc, String affectedRange, String recommended) {
            this.cve = cve;
            this.severity = severity;
            this.cvss = cvss;
            this.desc = desc;
            this.affectedRange = affectedRange;
            this.recommended = recommended;
        }
    }

    static {
        // Log4j Remote Code Execution (Log4Shell)
        registerAdvisory("org.apache.logging.log4j:log4j-core",
                new OfflineAdvisory("CVE-2021-44228", "CRITICAL", 10.0,
                        "Log4Shell: Remote Code Execution via JNDI injection in log messages.",
                        "[2.0-beta9, 2.15.0)", "2.17.1"));

        // Spring Framework Remote Code Execution (Spring4Shell)
        registerAdvisory("org.springframework:spring-beans",
                new OfflineAdvisory("CVE-2022-22965", "CRITICAL", 9.8,
                        "Spring4Shell: Remote Code Execution via ClassLoader access in data binding.",
                        "[5.3.0, 5.3.18)", "5.3.18"));
        registerAdvisory("org.springframework:spring-core",
                new OfflineAdvisory("CVE-2022-22965", "CRITICAL", 9.8,
                        "Spring4Shell: Remote Code Execution via ClassLoader access in data binding.",
                        "[5.3.0, 5.3.18)", "5.3.18"));

        // Jackson Databind Polymorphic Deserialization
        registerAdvisory("com.fasterxml.jackson.core:jackson-databind",
                new OfflineAdvisory("CVE-2019-12384", "HIGH", 8.1,
                        "Default typing deserialization flaw leading to arbitrary code execution.",
                        "[2.0.0, 2.9.9)", "2.13.0"));

        // Fastjson Deserialization RCE
        registerAdvisory("com.alibaba:fastjson",
                new OfflineAdvisory("CVE-2017-18349", "CRITICAL", 9.8,
                        "Arbitrary code execution during JSON deserialization via @type property.",
                        "<= 1.2.24", "1.2.83"));

        // Apache Commons Collections Deserialization
        registerAdvisory("commons-collections:commons-collections",
                new OfflineAdvisory("CVE-2015-7501", "CRITICAL", 9.8,
                        "InvokerTransformer vulnerability enables arbitrary command execution via Java deserialization.",
                        "[3.0, 3.2.2)", "3.2.2"));

        // SnakeYAML DoS & Deserialization
        registerAdvisory("org.yaml:snakeyaml",
                new OfflineAdvisory("CVE-2022-25857", "HIGH", 7.5,
                        "Denial of Service (StackOverflowError) via untrusted YAML document parsing.",
                        "< 1.31", "1.33"));
    }

    private static void registerAdvisory(String coordinate, OfflineAdvisory adv) {
        OFFLINE_DB.computeIfAbsent(coordinate.toLowerCase(), k -> new ArrayList<>()).add(adv);
    }

    public OSVClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
        this.gson = new Gson();
    }

    /**
     * Queries vulnerabilities for a dependency coordinate.
     */
    public List<DependencyVulnerability> queryVulnerabilities(int repositoryId, DependencyScanner.DependencyItem item) {
        List<DependencyVulnerability> list = new ArrayList<>();
        String coord = item.getCoordinate().toLowerCase();

        // Check offline database first
        if (OFFLINE_DB.containsKey(coord)) {
            for (OfflineAdvisory adv : OFFLINE_DB.get(coord)) {
                DependencyVulnerability dv = new DependencyVulnerability(
                        repositoryId,
                        item.getCoordinate(),
                        item.getVersion(),
                        adv.cve,
                        adv.severity,
                        adv.desc,
                        adv.affectedRange,
                        adv.recommended
                );
                dv.setCvssScore(adv.cvss);
                dv.setGroupId(item.getGroupId());
                dv.setArtifactId(item.getArtifactId());
                dv.setSource("OFFLINE_ADVISORY");
                list.add(dv);
            }
        }

        // Attempt online OSV query if possible
        try {
            JsonObject pkg = new JsonObject();
            pkg.addProperty("name", item.getCoordinate());
            pkg.addProperty("ecosystem", "Maven");

            JsonObject body = new JsonObject();
            body.add("package", pkg);
            if (!"UNKNOWN".equals(item.getVersion()) && !"LATEST".equals(item.getVersion())) {
                body.addProperty("version", item.getVersion());
            }

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(OSV_ENDPOINT))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                JsonObject json = gson.fromJson(resp.body(), JsonObject.class);
                if (json.has("vulns")) {
                    JsonArray vulns = json.getAsJsonArray("vulns");
                    for (JsonElement el : vulns) {
                        JsonObject vObj = el.getAsJsonObject();
                        String id = vObj.has("id") ? vObj.get("id").getAsString() : "CVE-UNKNOWN";
                        String summary = vObj.has("summary") ? vObj.get("summary").getAsString() : "Known Vulnerability";

                        boolean alreadyRecorded = list.stream().anyMatch(existing -> existing.getVulnerabilityId().equals(id));
                        if (!alreadyRecorded) {
                            DependencyVulnerability dv = new DependencyVulnerability(
                                    repositoryId,
                                    item.getCoordinate(),
                                    item.getVersion(),
                                    id,
                                    "HIGH",
                                    summary,
                                    "Affected",
                                    "Upgrade to latest release"
                            );
                            dv.setGroupId(item.getGroupId());
                            dv.setArtifactId(item.getArtifactId());
                            dv.setSource("OSV_API");
                            list.add(dv);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // Offline fallback succeeded
        }

        return list;
    }
}
