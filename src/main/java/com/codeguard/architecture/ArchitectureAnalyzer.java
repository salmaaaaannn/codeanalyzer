package com.codeguard.architecture;

import com.codeguard.model.Repository;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * High-level orchestrator for full codebase architectural analysis:
 * Multi-module discovery, package graphs, cycle detection, coupling metrics,
 * REST API discovery, and JPA Entity relationships.
 */
public class ArchitectureAnalyzer {

    private static final Logger LOGGER = Logger.getLogger(ArchitectureAnalyzer.class.getName());

    private final ModuleDetector moduleDetector;
    private final PackageDependencyAnalyzer packageAnalyzer;
    private final CouplingAnalyzer couplingAnalyzer;
    private final EndpointDetector endpointDetector;
    private final EntityRelationshipDetector entityDetector;

    public ArchitectureAnalyzer() {
        this(new ModuleDetector(), new PackageDependencyAnalyzer(), new CouplingAnalyzer(),
             new EndpointDetector(), new EntityRelationshipDetector());
    }

    public ArchitectureAnalyzer(ModuleDetector moduleDetector,
                                PackageDependencyAnalyzer packageAnalyzer,
                                CouplingAnalyzer couplingAnalyzer,
                                EndpointDetector endpointDetector,
                                EntityRelationshipDetector entityDetector) {
        this.moduleDetector = moduleDetector != null ? moduleDetector : new ModuleDetector();
        this.packageAnalyzer = packageAnalyzer != null ? packageAnalyzer : new PackageDependencyAnalyzer();
        this.couplingAnalyzer = couplingAnalyzer != null ? couplingAnalyzer : new CouplingAnalyzer();
        this.endpointDetector = endpointDetector != null ? endpointDetector : new EndpointDetector();
        this.entityDetector = entityDetector != null ? entityDetector : new EntityRelationshipDetector();
    }

    public ArchitectureReport analyzeRepository(Repository repository) {
        ArchitectureReport report = new ArchitectureReport();
        if (repository == null || repository.getLocalPath() == null || repository.getLocalPath().isBlank()) {
            return report;
        }

        String rootPath = repository.getLocalPath();
        LOGGER.info("Starting architecture analysis on repository: " + repository.getName() + " at " + rootPath);

        try {
            // 1. Module detection
            report.setModules(moduleDetector.detectModules(rootPath));

            // 2. Package dependencies & cycle detection
            PackageDependencyAnalyzer.DependencyResult depResult = packageAnalyzer.analyze(rootPath);
            report.setPackageCycles(depResult.getCycles());

            // 3. Coupling metrics (Ca, Ce, Instability)
            report.setCouplingMetrics(couplingAnalyzer.calculateMetrics(depResult.getPackageDependencies()));

            // 4. REST endpoints
            report.setRestEndpoints(endpointDetector.detectEndpoints(rootPath));

            // 5. JPA Entity relationships
            report.setEntityRelations(entityDetector.detectRelationships(rootPath));

            LOGGER.info("Architecture analysis completed successfully for " + repository.getName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error during architecture analysis: " + e.getMessage(), e);
        }

        return report;
    }

    public ModuleDetector getModuleDetector() { return moduleDetector; }
    public PackageDependencyAnalyzer getPackageAnalyzer() { return packageAnalyzer; }
    public CouplingAnalyzer getCouplingAnalyzer() { return couplingAnalyzer; }
    public EndpointDetector getEndpointDetector() { return endpointDetector; }
    public EntityRelationshipDetector getEntityDetector() { return entityDetector; }
}
