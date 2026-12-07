package com.codeguard;

import com.codeguard.architecture.*;
import com.codeguard.architecture.ArchitectureReport.EntityRelation;
import com.codeguard.architecture.ArchitectureReport.ModuleInfo;
import com.codeguard.architecture.ArchitectureReport.PackageCoupling;
import com.codeguard.architecture.ArchitectureReport.RestEndpoint;
import com.codeguard.model.Repository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ArchitectureTest {

    @Test
    @DisplayName("ModuleDetector discovers child modules from Maven pom.xml")
    void testModuleDetector(@TempDir Path tempDir) throws IOException {
        String parentPom = """
            <project>
                <modelVersion>4.0.0</modelVersion>
                <groupId>com.example</groupId>
                <artifactId>parent</artifactId>
                <version>1.0</version>
                <modules>
                    <module>core</module>
                    <module>web</module>
                </modules>
            </project>
        """;
        Files.writeString(tempDir.resolve("pom.xml"), parentPom);

        ModuleDetector detector = new ModuleDetector();
        List<ModuleInfo> modules = detector.detectModules(tempDir.toString());

        assertFalse(modules.isEmpty());
        ModuleInfo root = modules.get(0);
        assertEquals("MAVEN", root.getBuildType());
        assertEquals(2, root.getChildModules().size());
        assertTrue(root.getChildModules().contains("core"));
        assertTrue(root.getChildModules().contains("web"));
    }

    @Test
    @DisplayName("CouplingAnalyzer calculates Martin metrics (Ca, Ce, Instability)")
    void testCouplingAnalyzer() {
        CouplingAnalyzer ca = new CouplingAnalyzer();

        // pkgA -> pkgB
        // pkgA -> pkgC
        // pkgB -> pkgC
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("com.pkgA", Set.of("com.pkgB", "com.pkgC"));
        graph.put("com.pkgB", Set.of("com.pkgC"));
        graph.put("com.pkgC", Collections.emptySet());

        List<PackageCoupling> metrics = ca.calculateMetrics(graph);
        assertEquals(3, metrics.size());

        PackageCoupling pcA = metrics.stream().filter(m -> m.getPackageName().equals("com.pkgA")).findFirst().orElseThrow();
        assertEquals(0, pcA.getAfferentCoupling()); // No incoming
        assertEquals(2, pcA.getEfferentCoupling()); // 2 outgoing
        assertEquals(1.0, pcA.getInstability(), 0.01); // Maximally unstable

        PackageCoupling pcC = metrics.stream().filter(m -> m.getPackageName().equals("com.pkgC")).findFirst().orElseThrow();
        assertEquals(2, pcC.getAfferentCoupling()); // 2 incoming
        assertEquals(0, pcC.getEfferentCoupling()); // 0 outgoing
        assertEquals(0.0, pcC.getInstability(), 0.01); // Maximally stable
    }

    @Test
    @DisplayName("EndpointDetector discovers Spring @GetMapping and @PostMapping REST endpoints")
    void testEndpointDetector(@TempDir Path tempDir) throws IOException {
        String controllerCode = """
            package com.example.web;
            import org.springframework.web.bind.annotation.*;
            
            @RestController
            @RequestMapping("/api/v1/users")
            public class UserController {
                
                @GetMapping("/{id}")
                public String getUser() { return "user"; }
                
                @PostMapping
                public String createUser() { return "created"; }
            }
        """;

        Files.writeString(tempDir.resolve("UserController.java"), controllerCode);

        EndpointDetector detector = new EndpointDetector();
        List<RestEndpoint> endpoints = detector.detectEndpoints(tempDir.toString());

        assertEquals(2, endpoints.size());
        assertTrue(endpoints.stream().anyMatch(e -> "GET".equals(e.getHttpMethod()) && e.getUrlPattern().contains("/api/v1/users/{id}")));
        assertTrue(endpoints.stream().anyMatch(e -> "POST".equals(e.getHttpMethod()) && e.getUrlPattern().contains("/api/v1/users")));
    }

    @Test
    @DisplayName("EntityRelationshipDetector discovers JPA relationships (@ManyToOne, @OneToMany)")
    void testEntityRelationshipDetector(@TempDir Path tempDir) throws IOException {
        String orderEntityCode = """
            package com.example.model;
            import javax.persistence.*;
            import java.util.List;
            
            @Entity
            @Table(name = "orders")
            public class Order {
                @OneToMany
                private List<OrderItem> items;
                
                @ManyToOne
                private Customer customer;
            }
        """;

        Files.writeString(tempDir.resolve("Order.java"), orderEntityCode);

        EntityRelationshipDetector detector = new EntityRelationshipDetector();
        List<EntityRelation> relations = detector.detectRelationships(tempDir.toString());

        assertEquals(2, relations.size());
        assertTrue(relations.stream().anyMatch(r -> "OneToMany".equals(r.getRelationType()) && "OrderItem".equals(r.getTargetEntity())));
        assertTrue(relations.stream().anyMatch(r -> "ManyToOne".equals(r.getRelationType()) && "Customer".equals(r.getTargetEntity())));
    }

    @Test
    @DisplayName("ArchitectureAnalyzer coordinates full architectural scan")
    void testArchitectureAnalyzer(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("pom.xml"), "<project><modelVersion>4.0.0</modelVersion><groupId>test</groupId><artifactId>test</artifactId><version>1</version></project>");
        Files.writeString(tempDir.resolve("App.java"), "package com.app; public class App {}");

        Repository repo = new Repository();
        repo.setRepositoryId(10);
        repo.setLocalPath(tempDir.toString());

        ArchitectureAnalyzer analyzer = new ArchitectureAnalyzer();
        ArchitectureReport report = analyzer.analyzeRepository(repo);

        assertNotNull(report);
        assertFalse(report.getModules().isEmpty());
    }
}
